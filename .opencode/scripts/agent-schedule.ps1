<#
.SYNOPSIS
    HTTP-inspired coordination bus for local subagents working in worktrees:
    advisory leases, optimistic submissions/merge queue and a small evidence cache.

.DESCRIPTION
    Only the primary agent / origin / merge queue writes coordination state
    (claim, heartbeat, submit, resolve, release, prune, cache-put). Subagents
    only read SCHEDULE.md, `list`, `status` or `queue`.

    The worktree root is resolved from the current working directory via
    `git rev-parse --show-toplevel` (not from the script location), so the
    script can be launched from the main checkout against a subagent worktree.
    State lives in <git-common-dir>/agent-schedule/ and is shared by all
    worktrees:
      state.json   - active tasks/leases and queued submissions
      SCHEDULE.md  - generated table for humans and subagents
      cache.json   - content-addressed evidence cache (task action keys)

    A claimed path can be an exact repo-relative file or a directory pattern
    ending with `/**` (for example `src/main/java/.../controller/**`).
    Claims are advisory ownership/conflict hints: they keep concurrent
    writers away from overlapping resources, while final integration remains
    optimistic and is performed by the origin/merge queue via `submit` and
    `resolve`.

    HTTP-like semantics:
      409 Conflict  - overlapping claim or queued submission conflict
      412/422       - commit is not based on task baseSha / changed files
                      violate the allowed file set or commit has no changes
      404/410       - unknown task/submission or expired lease
      202 Accepted  - `submit` queues a commit for integration
      cache-get/put - content-addressed evidence cache (exit 0 on hit)

    Run on Windows (execution policy may be Restricted):
      powershell -NoProfile -ExecutionPolicy Bypass -File .opencode/scripts/agent-schedule.ps1 <command> ...

    Commands:
      list
      status
      claim  -Task T-142 [-Purpose "text"] -Files path1,dir/** [-BaseSha sha] [-Attempt 1] [-IdempotencyKey key]
      heartbeat -Task T-142
      submit -Task T-142 -Commit sha [-Checks "cmd=ok; ..."]
      queue
      resolve -Task T-142 -Result merged|conflict|rejected [-MergeCommit sha] [-Reason "text"]
      release -Task T-142
      prune  [-OlderThanMinutes 60]
      cache-get -Key key
      cache-put -Key key -Value value
#>
[CmdletBinding()]
param(
    [Parameter(Position = 0, Mandatory = $true)]
    [ValidateSet(
        'list', 'status', 'claim', 'heartbeat', 'submit', 'queue', 'resolve',
        'release', 'prune', 'cache-get', 'cache-put'
    )]
    [string]$Command,

    [string]$Task,
    [string]$Purpose = '',
    [string[]]$Files = @(),
    [string]$BaseSha = '',
    [int]$Attempt = 1,
    [string]$IdempotencyKey = '',
    [string]$Commit = '',
    [string]$Checks = '',
    [ValidateSet('merged', 'conflict', 'rejected')]
    [string]$Result = '',
    [string]$MergeCommit = '',
    [string]$Reason = '',
    [string]$Key = '',
    [string]$Value = '',
    [int]$OlderThanMinutes = 60,
    [int]$StaleAfterMinutes = 180
)

$ErrorActionPreference = 'Stop'

function Get-WorktreeRoot {
    $currentDirectory = (Get-Location).Path
    $out = & git -C $currentDirectory rev-parse --show-toplevel 2>$null
    if ($LASTEXITCODE -ne 0 -or -not $out) {
        throw "Cannot resolve worktree root for current directory: $currentDirectory"
    }
    return [IO.Path]::GetFullPath(([string]($out | Select-Object -First 1)).Trim())
}

function Get-CommonDir([string]$worktreeRoot) {
    $out = & git -C $worktreeRoot rev-parse --git-common-dir 2>$null
    if ($LASTEXITCODE -ne 0 -or -not $out) {
        throw "Cannot resolve git common dir for repository: $worktreeRoot"
    }
    $dir = ([string]($out | Select-Object -First 1)).Trim()
    if (-not [IO.Path]::IsPathRooted($dir)) {
        $dir = Join-Path $worktreeRoot $dir
    }
    return [IO.Path]::GetFullPath($dir)
}

try {
    $repoRoot = Get-WorktreeRoot
    $commonDir = Get-CommonDir $repoRoot
} catch {
    [Console]::Error.WriteLine("ERROR: $($_.Exception.Message)")
    exit 1
}

$stateDir = Join-Path $commonDir 'agent-schedule'
$statePath = Join-Path $stateDir 'state.json'
$schedulePath = Join-Path $stateDir 'SCHEDULE.md'
$cachePath = Join-Path $stateDir 'cache.json'

function Ensure-StateDirectory {
    [void][IO.Directory]::CreateDirectory($stateDir)
}

function Get-HeadSha {
    $out = & git -C $repoRoot rev-parse HEAD 2>$null
    if ($LASTEXITCODE -ne 0 -or -not $out) {
        throw "Cannot resolve HEAD commit for repository: $repoRoot"
    }
    return ([string]($out | Select-Object -First 1)).Trim()
}

function Resolve-CommitSha([string]$reference) {
    $trimmed = if ([string]::IsNullOrWhiteSpace($reference)) { 'HEAD' } else { $reference.Trim() }
    $out = & git -C $repoRoot rev-parse --verify "$trimmed^{commit}" 2>$null
    if ($LASTEXITCODE -ne 0 -or -not $out) {
        throw "Unknown commit: $reference"
    }
    return ([string]($out | Select-Object -First 1)).Trim()
}

function Test-CommitIsAncestor([string]$ancestorSha, [string]$descendantSha) {
    & git -C $repoRoot merge-base --is-ancestor $ancestorSha $descendantSha 2>$null
    return ($LASTEXITCODE -eq 0)
}

function Get-ChangedFiles([string]$baseSha, [string]$commitSha) {
    $out = & git -C $repoRoot diff --name-only "$baseSha..$commitSha" 2>$null
    if ($LASTEXITCODE -ne 0) {
        throw "Cannot compute changed files for $baseSha..$commitSha"
    }
    $changed = @()
    foreach ($line in @($out)) {
        $trimmed = ([string]$line).Trim().Replace('\', '/')
        if ($trimmed) {
            $changed += $trimmed
        }
    }
    return $changed
}

function Resolve-RepoPath([string]$rawPath) {
    $trimmed = $rawPath.Trim().Replace('\', '/')
    if (-not $trimmed) {
        throw 'Empty file path in claim'
    }
    if ([IO.Path]::IsPathRooted($trimmed) -or $trimmed.StartsWith('/')) {
        throw "Path must be relative to the worktree root: $rawPath"
    }
    $isDirectoryPattern = $trimmed.EndsWith('/') -or $trimmed.EndsWith('/*') -or $trimmed.EndsWith('/**')
    if ($isDirectoryPattern) {
        $trimmed = $trimmed.TrimEnd('/')
        if ($trimmed.EndsWith('/*')) {
            $trimmed = $trimmed.Substring(0, $trimmed.Length - 2)
        }
        if ($trimmed.EndsWith('/**')) {
            $trimmed = $trimmed.Substring(0, $trimmed.Length - 3)
        }
        $trimmed = $trimmed.TrimEnd('/')
    }
    if (-not $trimmed) {
        throw "Empty directory pattern in claim: $rawPath"
    }
    if ($trimmed.Contains('*') -or $trimmed.Contains('?')) {
        throw "Wildcards are supported only as a trailing directory pattern 'dir/**': $rawPath"
    }
    $segments = @()
    foreach ($piece in ($trimmed -split '/')) {
        if (-not $piece -or $piece -eq '.') {
            continue
        }
        if ($piece -eq '..') {
            throw "Path must stay inside the worktree: $rawPath"
        }
        $segments += $piece
    }
    if ($segments.Count -eq 0) {
        throw "Empty file path in claim: $rawPath"
    }
    $normalized = $segments -join '/'
    $lowerNormalized = $normalized.ToLowerInvariant()
    if ($lowerNormalized -eq '.git' -or $lowerNormalized.StartsWith('.git/')) {
        throw "Paths inside .git cannot be claimed: $rawPath"
    }
    if ($isDirectoryPattern) {
        return "$normalized/**"
    }
    return $normalized
}

function Test-FileClaimOverlap([string]$left, [string]$right) {
    $leftLower = $left.ToLowerInvariant()
    $rightLower = $right.ToLowerInvariant()
    $leftIsDirectory = $leftLower.EndsWith('/**')
    $rightIsDirectory = $rightLower.EndsWith('/**')
    if (-not $leftIsDirectory -and -not $rightIsDirectory) {
        return $leftLower -eq $rightLower
    }
    if ($leftIsDirectory -and -not $rightIsDirectory) {
        $leftPrefix = $leftLower.Substring(0, $leftLower.Length - 3)
        return $rightLower -eq $leftPrefix -or $rightLower.StartsWith("$leftPrefix/")
    }
    if (-not $leftIsDirectory -and $rightIsDirectory) {
        $rightPrefix = $rightLower.Substring(0, $rightLower.Length - 3)
        return $leftLower -eq $rightPrefix -or $leftLower.StartsWith("$rightPrefix/")
    }
    $leftPrefix = $leftLower.Substring(0, $leftLower.Length - 3)
    $rightPrefix = $rightLower.Substring(0, $rightLower.Length - 3)
    return $leftPrefix -eq $rightPrefix `
        -or $leftPrefix.StartsWith("$rightPrefix/") `
        -or $rightPrefix.StartsWith("$leftPrefix/")
}

function Read-State {
    $empty = @{ version = 2; tasks = @(); submissions = @() }
    if (-not (Test-Path -LiteralPath $statePath)) {
        return $empty
    }
    $raw = [IO.File]::ReadAllText($statePath, [Text.Encoding]::UTF8)
    if (-not $raw.Trim()) {
        return $empty
    }
    $obj = $raw | ConvertFrom-Json
    $tasks = @()
    if ($null -ne $obj.tasks) {
        foreach ($source in @($obj.tasks)) {
            if ($null -eq $source) { continue }
            $since = if ($null -ne $source.sinceEpoch) { [long]$source.sinceEpoch } else { 0L }
            $updated = if ($null -ne $source.updatedEpoch) { [long]$source.updatedEpoch } else { $since }
            $leaseMinutes = if ($null -ne $source.leaseMinutes) { [int]$source.leaseMinutes } else { 180 }
            $expires = if ($null -ne $source.expiresEpoch) {
                [long]$source.expiresEpoch
            } else {
                $updated + ([long]$leaseMinutes * 60)
            }
            $taskId = [string]$source.taskId
            $attempt = if ($null -ne $source.attempt) { [int]$source.attempt } else { 1 }
            $idempotencyKey = if ($null -ne $source.idempotencyKey -and [string]$source.idempotencyKey) {
                [string]$source.idempotencyKey
            } else {
                "$taskId-$attempt"
            }
            $normalizedFiles = @()
            if ($null -ne $source.files) {
                $normalizedFiles = @($source.files | ForEach-Object { [string]$_ })
            }
            $tasks += [pscustomobject]@{
                taskId         = $taskId
                purpose        = [string]$source.purpose
                files          = $normalizedFiles
                baseSha        = if ($null -ne $source.baseSha) { [string]$source.baseSha } else { '' }
                attempt        = $attempt
                idempotencyKey = $idempotencyKey
                status         = if ($null -ne $source.status -and [string]$source.status) { [string]$source.status } else { 'active' }
                sinceEpoch     = $since
                updatedEpoch   = $updated
                expiresEpoch   = $expires
                leaseMinutes   = $leaseMinutes
            }
        }
    }
    $submissions = @()
    if ($null -ne $obj.submissions) {
        foreach ($source in @($obj.submissions)) {
            if ($null -eq $source) { continue }
            $changed = @()
            if ($null -ne $source.changedFiles) {
                $changed = @($source.changedFiles | ForEach-Object { [string]$_ })
            }
            $submitted = if ($null -ne $source.submittedEpoch) { [long]$source.submittedEpoch } else { 0L }
            $updated = if ($null -ne $source.updatedEpoch) { [long]$source.updatedEpoch } else { $submitted }
            $submissions += [pscustomobject]@{
                taskId         = [string]$source.taskId
                commitSha      = [string]$source.commitSha
                baseSha        = [string]$source.baseSha
                changedFiles   = $changed
                checks         = if ($null -ne $source.checks) { [string]$source.checks } else { '' }
                status         = if ($null -ne $source.status -and [string]$source.status) { [string]$source.status } else { 'queued' }
                submittedEpoch = $submitted
                updatedEpoch   = $updated
            }
        }
    }
    return @{ version = 2; tasks = $tasks; submissions = $submissions }
}

function Read-Cache {
    $empty = @{ version = 1; entries = @() }
    if (-not (Test-Path -LiteralPath $cachePath)) {
        return $empty
    }
    $raw = [IO.File]::ReadAllText($cachePath, [Text.Encoding]::UTF8)
    if (-not $raw.Trim()) {
        return $empty
    }
    $obj = $raw | ConvertFrom-Json
    $entries = @()
    if ($null -ne $obj.entries) {
        foreach ($source in @($obj.entries)) {
            if ($null -eq $source) { continue }
            $entries += [pscustomobject]@{
                key          = [string]$source.key
                value        = [string]$source.value
                updatedEpoch = if ($null -ne $source.updatedEpoch) { [long]$source.updatedEpoch } else { 0L }
            }
        }
    }
    return @{ version = 1; entries = $entries }
}

function Format-Epoch([long]$epoch) {
    if ($epoch -le 0) { return '-' }
    return [DateTimeOffset]::FromUnixTimeSeconds($epoch).LocalDateTime.ToString('yyyy-MM-dd HH:mm')
}

function Format-ShortSha([string]$sha) {
    if ([string]::IsNullOrWhiteSpace($sha)) { return '-' }
    if ($sha.Length -le 8) { return $sha }
    return $sha.Substring(0, 8)
}

function Escape-MarkdownCell([string]$text) {
    if ($null -eq $text) { return '-' }
    $escaped = $text -replace '\|', '\|'
    $escaped = $escaped -replace "`r?`n", ' '
    if (-not $escaped.Trim()) { return '-' }
    return $escaped
}

function ConvertTo-QueueMarkdown($state) {
    $sb = New-Object System.Text.StringBuilder
    $queued = @($state.submissions | Where-Object { $null -ne $_ -and [string]$_.status -eq 'queued' })
    if ($queued.Count -eq 0) {
        [void]$sb.AppendLine('_No queued submissions._')
        return $sb.ToString()
    }
    [void]$sb.AppendLine('| Task | Commit | Base | Changed files | Checks | Queued |')
    [void]$sb.AppendLine('|---|---|---|---|---|---|')
    foreach ($s in ($queued | Sort-Object { [long]$_.submittedEpoch }, { [string]$_.taskId })) {
        $changed = @($s.changedFiles | ForEach-Object { '`' + [string]$_ + '`' }) -join ', '
        if (-not $changed) { $changed = '-' }
        [void]$sb.AppendLine(
            "| $($s.taskId) | $(Format-ShortSha ([string]$s.commitSha)) | $(Format-ShortSha ([string]$s.baseSha)) | $changed | $(Escape-MarkdownCell ([string]$s.checks)) | $(Format-Epoch ([long]$s.submittedEpoch)) |"
        )
    }
    return $sb.ToString()
}

function ConvertTo-TableMarkdown($state) {
    $sb = New-Object System.Text.StringBuilder
    [void]$sb.AppendLine('<!-- Generated by .opencode/scripts/agent-schedule.ps1. Do not edit by hand. -->')
    [void]$sb.AppendLine()
    $tasks = @($state.tasks | Where-Object { $null -ne $_ })
    if ($tasks.Count -eq 0) {
        [void]$sb.AppendLine('_No active tasks._')
    } else {
        [void]$sb.AppendLine('| Task | Purpose | Files | Status | Base | Expires | Since |')
        [void]$sb.AppendLine('|---|---|---|---|---|---|---|')
        foreach ($t in ($tasks | Sort-Object { [string]$_.taskId })) {
            $purposeText = Escape-MarkdownCell ([string]$t.purpose)
            $fileList = @($t.files | ForEach-Object { '`' + [string]$_ + '`' }) -join ', '
            if (-not $fileList) { $fileList = '-' }
            [void]$sb.AppendLine(
                "| $($t.taskId) | $purposeText | $fileList | $($t.status) | $(Format-ShortSha ([string]$t.baseSha)) | $(Format-Epoch ([long]$t.expiresEpoch)) | $(Format-Epoch ([long]$t.sinceEpoch)) |"
            )
        }
    }
    $queued = @($state.submissions | Where-Object { $null -ne $_ -and [string]$_.status -eq 'queued' })
    if ($queued.Count -gt 0) {
        [void]$sb.AppendLine()
        [void]$sb.AppendLine('### Merge queue')
        [void]$sb.AppendLine()
        [void]$sb.Append((ConvertTo-QueueMarkdown $state))
    }
    return $sb.ToString()
}

function Write-FileAtomic([string]$path, [string]$content) {
    Ensure-StateDirectory
    $tmp = "$path.tmp"
    $enc = New-Object System.Text.UTF8Encoding($false)
    [IO.File]::WriteAllText($tmp, $content, $enc)
    Move-Item -LiteralPath $tmp -Destination $path -Force
}

function Save-Schedule($state) {
    $json = ($state | ConvertTo-Json -Depth 8) + [Environment]::NewLine
    Write-FileAtomic $statePath $json
    $md = ConvertTo-TableMarkdown $state
    Write-FileAtomic $schedulePath $md
    [Console]::Out.Write($md)
}

function Save-Cache($cache) {
    $json = ($cache | ConvertTo-Json -Depth 6) + [Environment]::NewLine
    Write-FileAtomic $cachePath $json
}

function Remove-TaskAndSubmissions($state, [string]$taskId) {
    $state.tasks = @($state.tasks | Where-Object { [string]$_.taskId -ne $taskId })
    if ($null -ne $state.submissions) {
        $state.submissions = @($state.submissions | Where-Object { [string]$_.taskId -ne $taskId })
    }
}

function Prune-TasksByAge($state, [int]$Minutes) {
    $now = [DateTimeOffset]::UtcNow.ToUnixTimeSeconds()
    $cutoff = $now - ([long]$Minutes * 60)
    $kept = @()
    $removed = @()
    $removedIds = @{}
    foreach ($task in @($state.tasks | Where-Object { $null -ne $_ })) {
        $isExpired = ($null -ne $task.expiresEpoch -and [long]$task.expiresEpoch -gt 0 -and [long]$task.expiresEpoch -lt $now)
        if ([long]$task.updatedEpoch -lt $cutoff -or $isExpired) {
            $removed += $task
            $removedIds[[string]$task.taskId] = $true
        } else {
            $kept += $task
        }
    }
    $state.tasks = @($kept)
    $keptSubmissions = @()
    foreach ($submission in @($state.submissions | Where-Object { $null -ne $_ })) {
        $submissionTaskId = [string]$submission.taskId
        $taskExists = @($state.tasks | Where-Object { [string]$_.taskId -eq $submissionTaskId }).Count -gt 0
        if ($taskExists -and -not $removedIds.ContainsKey($submissionTaskId)) {
            $keptSubmissions += $submission
        }
    }
    $state.submissions = @($keptSubmissions)
    return $removed
}

function Find-Task($state, [string]$taskId) {
    foreach ($task in @($state.tasks | Where-Object { $null -ne $_ })) {
        if ([string]$task.taskId -eq $taskId) {
            return $task
        }
    }
    return $null
}

function Fail([string]$message, $state = $null) {
    [Console]::Error.WriteLine("ERROR: $message")
    if ($null -ne $state) {
        [Console]::Out.Write((ConvertTo-TableMarkdown $state))
    }
    exit 1
}

$mutex = [System.Threading.Mutex]::new($false, 'OracleFX.AgentSchedule')
$locked = $false
try {
    $locked = $mutex.WaitOne(10000)
    if (-not $locked) {
        Fail 'Schedule is busy (could not acquire mutex within 10s).'
    }

    $state = Read-State

    switch ($Command) {
        'list' {
            # Read-only: subagents use this command and must not mutate the schedule.
            [Console]::Out.Write((ConvertTo-TableMarkdown $state))
        }

        'status' {
            # Read-only machine-readable snapshot for coordinators/subagents.
            [Console]::Out.Write(($state | ConvertTo-Json -Depth 8))
        }

        'queue' {
            # Read-only view of the integration queue.
            [Console]::Out.Write((ConvertTo-QueueMarkdown $state))
        }

        'claim' {
            if ([string]::IsNullOrWhiteSpace($Task)) {
                Fail '[422] -Task is required for claim.'
            }
            if ($StaleAfterMinutes -lt 1) {
                Fail '[422] -StaleAfterMinutes must be >= 1.'
            }
            if ($Attempt -lt 1) {
                Fail '[422] -Attempt must be >= 1.'
            }
            $rawFiles = @()
            foreach ($entry in $Files) {
                foreach ($piece in (([string]$entry) -split '[,;]')) {
                    $trimmedPiece = $piece.Trim()
                    if ($trimmedPiece) { $rawFiles += $trimmedPiece }
                }
            }
            if ($rawFiles.Count -eq 0) {
                Fail '[422] -Files is required for claim (comma-separated list of repo-relative paths).'
            }
            $resolvedBaseSha = ''
            try {
                $resolvedBaseSha = Resolve-CommitSha $BaseSha
            } catch {
                Fail "[422] $($_.Exception.Message)" $state
            }
            $tasks = @($state.tasks | Where-Object { $null -ne $_ })
            $staleTasks = @(Prune-TasksByAge $state $StaleAfterMinutes)
            if ($staleTasks.Count -gt 0) {
                [Console]::Error.WriteLine(
                    'Auto-pruned stale tasks: ' + (($staleTasks | ForEach-Object { [string]$_.taskId }) -join ', ')
                )
            }
            $tasks = @($state.tasks | Where-Object { $null -ne $_ })
            if (@($tasks | Where-Object { [string]$_.taskId -eq $Task }).Count -gt 0) {
                Fail "[409 Conflict] Task '$Task' already exists in the schedule." $state
            }
            $normalized = @()
            $seen = @{}
            try {
                foreach ($f in $rawFiles) {
                    $rel = Resolve-RepoPath $f
                    $key = $rel.ToLowerInvariant()
                    if (-not $seen.ContainsKey($key)) {
                        $seen[$key] = $true
                        $normalized += $rel
                    }
                }
            } catch {
                Fail "[422] $($_.Exception.Message)" $state
            }
            $conflicts = @()
            foreach ($existing in $tasks) {
                foreach ($held in @($existing.files)) {
                    $heldText = [string]$held
                    foreach ($candidate in $normalized) {
                        if (Test-FileClaimOverlap $candidate $heldText) {
                            $conflicts += "$candidate conflicts with $heldText (held by $($existing.taskId))"
                        }
                    }
                }
            }
            if ($conflicts.Count -gt 0) {
                Fail ("[409 Conflict] Files already claimed: " + ($conflicts -join '; ')) $state
            }
            $now = [DateTimeOffset]::UtcNow.ToUnixTimeSeconds()
            $resolvedIdempotencyKey = if ([string]::IsNullOrWhiteSpace($IdempotencyKey)) {
                "$Task-$Attempt"
            } else {
                $IdempotencyKey.Trim()
            }
            $newTask = [pscustomobject]@{
                taskId         = $Task
                purpose        = $Purpose
                files          = @($normalized)
                baseSha        = $resolvedBaseSha
                attempt        = $Attempt
                idempotencyKey = $resolvedIdempotencyKey
                status         = 'active'
                sinceEpoch     = $now
                updatedEpoch   = $now
                expiresEpoch   = $now + ([long]$StaleAfterMinutes * 60)
                leaseMinutes   = $StaleAfterMinutes
            }
            $state.tasks = @($tasks + $newTask)
            Save-Schedule $state
        }

        'heartbeat' {
            if ([string]::IsNullOrWhiteSpace($Task)) {
                Fail '[422] -Task is required for heartbeat.'
            }
            $taskEntry = Find-Task $state $Task
            if ($null -eq $taskEntry) {
                Fail "[404] Task '$Task' not found in the schedule." $state
            }
            $now = [DateTimeOffset]::UtcNow.ToUnixTimeSeconds()
            if ([long]$taskEntry.expiresEpoch -gt 0 -and [long]$taskEntry.expiresEpoch -lt $now) {
                Fail "[410] Lease for task '$Task' has expired; prune or re-claim it." $state
            }
            $leaseMinutes = [int]$taskEntry.leaseMinutes
            if ($leaseMinutes -lt 1) { $leaseMinutes = 180 }
            $taskEntry.updatedEpoch = $now
            $taskEntry.expiresEpoch = $now + ([long]$leaseMinutes * 60)
            Save-Schedule $state
        }

        'submit' {
            if ([string]::IsNullOrWhiteSpace($Task)) {
                Fail '[422] -Task is required for submit.'
            }
            if ([string]::IsNullOrWhiteSpace($Commit)) {
                Fail '[422] -Commit is required for submit.'
            }
            $taskEntry = Find-Task $state $Task
            if ($null -eq $taskEntry) {
                Fail "[404] Task '$Task' not found in the schedule." $state
            }
            if ([string]$taskEntry.status -eq 'queued') {
                Fail "[409 Conflict] Task '$Task' already has a queued submission." $state
            }
            if ([string]::IsNullOrWhiteSpace([string]$taskEntry.baseSha)) {
                Fail "[422] Task '$Task' has no baseSha; re-claim it before submit." $state
            }
            $resolvedCommitSha = ''
            try {
                $resolvedCommitSha = Resolve-CommitSha $Commit
            } catch {
                Fail "[422] $($_.Exception.Message)" $state
            }
            $baseSha = [string]$taskEntry.baseSha
            if (-not (Test-CommitIsAncestor $baseSha $resolvedCommitSha)) {
                Fail "[412 Precondition Failed] Commit $resolvedCommitSha is not based on task base $baseSha." $state
            }
            $changedFiles = @()
            try {
                $changedFiles = @(Get-ChangedFiles $baseSha $resolvedCommitSha)
            } catch {
                Fail "[422] $($_.Exception.Message)" $state
            }
            if ($changedFiles.Count -eq 0) {
                Fail "[422] Commit $resolvedCommitSha has no changes relative to base $baseSha." $state
            }
            $violations = @()
            foreach ($changedFile in $changedFiles) {
                $allowed = $false
                foreach ($allowedPattern in @($taskEntry.files)) {
                    if (Test-FileClaimOverlap ([string]$changedFile) ([string]$allowedPattern)) {
                        $allowed = $true
                        break
                    }
                }
                if (-not $allowed) {
                    $violations += $changedFile
                }
            }
            if ($violations.Count -gt 0) {
                Fail ("[422] Changed files are outside the allowed file set: " + ($violations -join ', ')) $state
            }
            $now = [DateTimeOffset]::UtcNow.ToUnixTimeSeconds()
            $existingSubmissions = @($state.submissions | Where-Object { $null -ne $_ })
            $submission = [pscustomobject]@{
                taskId         = $Task
                commitSha      = $resolvedCommitSha
                baseSha        = $baseSha
                changedFiles   = @($changedFiles)
                checks         = $Checks
                status         = 'queued'
                submittedEpoch = $now
                updatedEpoch   = $now
            }
            $state.submissions = @($existingSubmissions + $submission)
            $taskEntry.status = 'queued'
            $taskEntry.updatedEpoch = $now
            $leaseMinutes = [int]$taskEntry.leaseMinutes
            if ($leaseMinutes -lt 1) { $leaseMinutes = 180 }
            $taskEntry.expiresEpoch = $now + ([long]$leaseMinutes * 60)
            Save-Schedule $state
        }

        'resolve' {
            if ([string]::IsNullOrWhiteSpace($Task)) {
                Fail '[422] -Task is required for resolve.'
            }
            if ([string]::IsNullOrWhiteSpace($Result)) {
                Fail '[422] -Result is required for resolve (merged|conflict|rejected).'
            }
            $taskEntry = Find-Task $state $Task
            if ($null -eq $taskEntry) {
                Fail "[404] Task '$Task' not found in the schedule." $state
            }
            $submission = @($state.submissions | Where-Object {
                $null -ne $_ -and [string]$_.taskId -eq $Task -and [string]$_.status -eq 'queued'
            } | Select-Object -Last 1)
            if ($submission.Count -eq 0) {
                Fail "[409 Conflict] No queued submission for task '$Task'." $state
            }
            $now = [DateTimeOffset]::UtcNow.ToUnixTimeSeconds()
            if ($Result -eq 'merged') {
                Remove-TaskAndSubmissions $state $Task
            } else {
                $state.submissions = @($state.submissions | Where-Object {
                    -not ($null -ne $_ -and [string]$_.taskId -eq $Task -and [string]$_.status -eq 'queued')
                })
                $taskEntry.status = 'rework'
                $taskEntry.updatedEpoch = $now
                $leaseMinutes = [int]$taskEntry.leaseMinutes
                if ($leaseMinutes -lt 1) { $leaseMinutes = 180 }
                $taskEntry.expiresEpoch = $now + ([long]$leaseMinutes * 60)
                if (-not [string]::IsNullOrWhiteSpace($Reason)) {
                    [Console]::Error.WriteLine("Resolve $Task ($Result): $Reason")
                }
            }
            if ($Result -eq 'merged' -and -not [string]::IsNullOrWhiteSpace($MergeCommit)) {
                [Console]::Error.WriteLine("Merged $Task as $MergeCommit")
            }
            Save-Schedule $state
        }

        'release' {
            if ([string]::IsNullOrWhiteSpace($Task)) {
                Fail '[422] -Task is required for release.'
            }
            $taskEntry = Find-Task $state $Task
            if ($null -eq $taskEntry) {
                Fail "[404] Task '$Task' not found in the schedule." $state
            }
            Remove-TaskAndSubmissions $state $Task
            Save-Schedule $state
        }

        'prune' {
            if ($OlderThanMinutes -lt 1) {
                Fail '[422] -OlderThanMinutes must be >= 1.'
            }
            $removed = @(Prune-TasksByAge $state $OlderThanMinutes)
            if ($removed.Count -gt 0) {
                [Console]::Error.WriteLine('Pruned: ' + (($removed | ForEach-Object { [string]$_.taskId }) -join ', '))
            } else {
                [Console]::Error.WriteLine('Pruned: none')
            }
            Save-Schedule $state
        }

        'cache-get' {
            if ([string]::IsNullOrWhiteSpace($Key)) {
                Fail '[422] -Key is required for cache-get.'
            }
            $cache = Read-Cache
            $entry = @($cache.entries | Where-Object { [string]$_.key -eq $Key } | Select-Object -Last 1)
            if ($entry.Count -eq 0) {
                exit 1
            }
            [Console]::Out.Write([string]$entry[0].value)
        }

        'cache-put' {
            if ([string]::IsNullOrWhiteSpace($Key)) {
                Fail '[422] -Key is required for cache-put.'
            }
            $cache = Read-Cache
            $now = [DateTimeOffset]::UtcNow.ToUnixTimeSeconds()
            $found = $false
            $updatedEntries = @()
            foreach ($entry in @($cache.entries | Where-Object { $null -ne $_ })) {
                if ([string]$entry.key -eq $Key) {
                    $updatedEntries += [pscustomobject]@{
                        key          = $Key
                        value        = $Value
                        updatedEpoch = $now
                    }
                    $found = $true
                } else {
                    $updatedEntries += $entry
                }
            }
            if (-not $found) {
                $updatedEntries += [pscustomobject]@{
                    key          = $Key
                    value        = $Value
                    updatedEpoch = $now
                }
            }
            $cache.entries = @($updatedEntries)
            Save-Cache $cache
        }
    }
} finally {
    if ($locked) {
        try { $mutex.ReleaseMutex() } catch { }
    }
    $mutex.Dispose()
}
