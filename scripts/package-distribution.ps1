param(
    [Parameter(Mandatory = $true, Position = 0)]
    [string]$Version,

    [Parameter(Mandatory = $false, Position = 1)]
    [string]$ProjectRoot = $env:ORACLEFX_PROJECT_ROOT
)

$ErrorActionPreference = "Stop"

if ([string]::IsNullOrWhiteSpace($ProjectRoot)) {
    $ProjectRoot = Split-Path -Parent $PSScriptRoot
}
if (-not (Test-Path -LiteralPath $ProjectRoot -PathType Container)) {
    throw "Каталог проекта не найден: $ProjectRoot"
}
$root = (Resolve-Path -LiteralPath $ProjectRoot).Path
if (-not (Test-Path -LiteralPath (Join-Path $root "pom.xml") -PathType Leaf)) {
    throw "В каталоге проекта нет pom.xml: $root"
}
Set-Location $root

if ($Version -notmatch '^[0-9]+\.[0-9]+\.[0-9]+$') {
    throw "Версия должна иметь вид X.Y.Z, получено: $Version"
}

$appImage = "target\installer\OracleFX"
$exe = Join-Path $appImage "OracleFX.exe"
$appConfig = Join-Path $appImage "app\OracleFX.cfg"
$runtimeJava = Join-Path $appImage "runtime\bin\java.exe"
$runtimeModules = Join-Path $appImage "runtime\lib\modules"
foreach ($required in @($exe, $appConfig, $runtimeJava, $runtimeModules)) {
    if (-not (Test-Path $required)) {
        throw "Не найден обязательный файл app-image: $required"
    }
}

$dist = "target\dist"
New-Item -ItemType Directory -Force -Path $dist | Out-Null

$archivePath = Join-Path $dist "OracleFX-$Version-windows-x64.zip"
if (Test-Path -LiteralPath $archivePath) {
    Remove-Item -LiteralPath $archivePath -Force
}

# bsdtar из состава Windows создаёт zip с корректными прямыми слешами и папкой OracleFX/ сверху.
$tar = if ($env:SystemRoot) { Join-Path $env:SystemRoot "System32\tar.exe" } else { $null }
if (-not $tar -or -not (Test-Path -LiteralPath $tar -PathType Leaf)) {
    $tarCommand = Get-Command tar.exe -ErrorAction SilentlyContinue
    if (-not $tarCommand) {
        throw "Не найден tar.exe (ни в $env:SystemRoot\System32, ни в PATH)"
    }
    $tar = $tarCommand.Source
}
& $tar -a -c -f $archivePath -C "target\installer" OracleFX
if ($LASTEXITCODE -ne 0) {
    throw "$tar не смог создать архив: $archivePath"
}

Add-Type -AssemblyName System.IO.Compression.FileSystem
$zip = [System.IO.Compression.ZipFile]::OpenRead($archivePath)
try {
    $entries = @($zip.Entries | ForEach-Object { $_.FullName })
} finally {
    $zip.Dispose()
}

if ($entries.Count -eq 0) {
    throw "Архив пуст: $archivePath"
}

$requiredEntries = @(
    "OracleFX/OracleFX.exe",
    "OracleFX/app/OracleFX.cfg",
    "OracleFX/runtime/bin/java.exe",
    "OracleFX/runtime/lib/modules"
)
foreach ($entry in $entries) {
    if ($entry.Contains('\')) {
        throw "В архиве некорректный разделитель пути: $entry"
    }
    if ($entry -ne "OracleFX" -and $entry -ne "OracleFX/" -and -not $entry.StartsWith("OracleFX/")) {
        throw "В архиве есть запись вне папки OracleFX/: $entry"
    }
    if ($entry -match '(^|/)target/') {
        throw "В архив попал target-мусор: $entry"
    }
    if ($entry -match '^OracleFX/[^/]+\.jar$') {
        throw "В архив попал thin JAR: $entry"
    }
}
foreach ($required in $requiredEntries) {
    if ($entries -notcontains $required) {
        throw "В архиве отсутствует обязательный файл: $required"
    }
}
if (-not ($entries | Where-Object { $_.StartsWith("OracleFX/app/") })) {
    throw "В архиве отсутствует папка OracleFX/app/"
}
if (-not ($entries | Where-Object { $_.StartsWith("OracleFX/runtime/") })) {
    throw "В архиве отсутствует папка OracleFX/runtime/"
}

Write-Host "Архив создан: $archivePath"
