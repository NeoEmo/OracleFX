param(
    [Parameter(Mandatory = $false, Position = 0)]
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

$jar = Get-ChildItem target -Filter "OracleFX-*.jar" |
    Where-Object { $_.Name -notlike "original-*" } |
    Sort-Object LastWriteTime -Descending |
    Select-Object -First 1
if (-not $jar) {
    throw "JAR не найден в target; сначала выполните make check"
}

$moduleDescription = (& jar --describe-module --file $jar.FullName 2>&1) -join "`n"
if ($LASTEXITCODE -ne 0) {
    throw "jar --describe-module завершился с ошибкой:`n$moduleDescription"
}
if ($moduleDescription -notmatch "org\.fxstudy\.oraclefx" -or $moduleDescription -notmatch "com\.google\.gson") {
    throw "Дескриптор модуля не содержит ожидаемых зависимостей:`n$moduleDescription"
}
if ($moduleDescription -notmatch "requires com\.h2database") {
    throw "Дескриптор модуля должен требовать com.h2database:`n$moduleDescription"
}
if ($moduleDescription -notmatch "requires javafx\.media") {
    throw "Дескриптор модуля должен требовать javafx.media:`n$moduleDescription"
}
if ($moduleDescription -match "requires java\.desktop") {
    throw "Дескриптор модуля не должен требовать java.desktop:`n$moduleDescription"
}

$entries = & jar tf $jar.FullName
$required = @(
    "module-info.class",
    "org/fxstudy/oraclefx/fixtures/ru/cards.json",
    "org/fxstudy/oraclefx/fixtures/en/cards.json",
    "org/fxstudy/oraclefx/fixtures/ru/predictions/question.json",
    "org/fxstudy/oraclefx/fixtures/en/predictions/question.json",
    "org/fxstudy/oraclefx/fixtures/ru/predictions/full-one.json",
    "org/fxstudy/oraclefx/fixtures/en/predictions/full-one.json",
    "org/fxstudy/oraclefx/fixtures/ru/predictions/major-one.json",
    "org/fxstudy/oraclefx/fixtures/en/predictions/major-one.json",
    "org/fxstudy/oraclefx/fixtures/ru/predictions/three-card.json",
    "org/fxstudy/oraclefx/fixtures/en/predictions/three-card.json",
    "org/fxstudy/oraclefx/fixtures/ru/text/oracle.json",
    "org/fxstudy/oraclefx/fixtures/en/text/oracle.json",
    "org/fxstudy/oraclefx/content/yes_no_seed.json",
    "org/fxstudy/oraclefx/messages.properties",
    "org/fxstudy/oraclefx/messages_en.properties",
    "org/fxstudy/oraclefx/fonts/PT_Serif-Web-Regular.ttf",
    "org/fxstudy/oraclefx/fonts/PT_Serif-Web-Bold.ttf",
    "org/fxstudy/oraclefx/fonts/PT_Serif-Web-Italic.ttf",
    "org/fxstudy/oraclefx/fonts/PT_Serif-Web-BoldItalic.ttf",
    "org/fxstudy/oraclefx/fonts/OFL.txt",
    "org/fxstudy/oraclefx/hello-view.fxml",
    "org/fxstudy/oraclefx/styles/Styles.css",
    "org/fxstudy/oraclefx/styles/Theme.css",
    "org/fxstudy/oraclefx/music/AUTHORS.md",
    "org/fxstudy/oraclefx/music/Nocturnal-Ritual.mp3",
    "org/fxstudy/oraclefx/music/Nocturnal-Ritual-2.mp3",
    "org/fxstudy/oraclefx/music/Fortune-Tellers-Chamber.mp3",
    "org/fxstudy/oraclefx/music/Fortune-Tellers-Chamber-2.mp3",
    "org/fxstudy/oraclefx/sfx/AUTHORS.md",
    "org/fxstudy/oraclefx/sfx/ui/ui-click.wav",
    "org/fxstudy/oraclefx/sfx/ui/reset.wav",
    "org/fxstudy/oraclefx/sfx/cardSound/card-drop.wav",
    "org/fxstudy/oraclefx/sfx/cardSound/card-pick.wav",
    "org/fxstudy/oraclefx/sfx/cardSound/card-flip.wav",
    "org/fxstudy/oraclefx/sfx/cardSound/card-flip-2.wav",
    "org/fxstudy/oraclefx/sfx/cardSound/card-shuffle.wav",
    "org/fxstudy/oraclefx/sfx/prediction/prediction-reveal.wav",
    "org/fxstudy/oraclefx/sfx/oracle/oracle-voice.wav",
    "org/fxstudy/oraclefx/sfx/oracle/oracle-blip.wav",
    "org/fxstudy/oraclefx/cursors/default.png",
    "org/fxstudy/oraclefx/cursors/interactive.png",
    "org/fxstudy/oraclefx/cursors/text.png",
    "org/fxstudy/oraclefx/cards/README.md"
)
foreach ($entry in $required) {
    if ($entries -notcontains $entry) {
        throw "В JAR отсутствует $entry"
    }
}
for ($cardId = 0; $cardId -lt 78; $cardId++) {
    $cardEntry = "org/fxstudy/oraclefx/cards/card-{0:D2}.png" -f $cardId
    if ($entries -notcontains $cardEntry) {
        throw "В JAR отсутствует PNG-ассет карты: $cardEntry"
    }
}

$jlinkJava = "target\OracleFX\bin\java.exe"
if (-not (Test-Path $jlinkJava)) {
    throw "Не найден jlink-образ: $jlinkJava"
}
$modules = & $jlinkJava --list-modules
if ($LASTEXITCODE -ne 0 -or -not ($modules -match "com\.google\.gson")) {
    throw "В jlink-образе нет модуля com.google.gson"
}
if (-not ($modules -match "com\.h2database")) {
    throw "В jlink-образе нет модуля com.h2database"
}
if (-not ($modules -match "javafx\.media")) {
    throw "В jlink-образе нет модуля javafx.media"
}

$gson = Get-ChildItem "$env:USERPROFILE\.m2\repository\com\google\code\gson\gson" -Recurse -Filter "gson-*.jar" |
    Where-Object { $_.Name -notlike "*-sources.jar" -and $_.Name -notlike "*-javadoc.jar" } |
    Sort-Object { [version]($_.BaseName -replace "^gson-", "") } |
    Select-Object -Last 1
if (-not $gson) {
    throw "Не найден Gson в локальном Maven-репозитории"
}
$h2 = Get-ChildItem "$env:USERPROFILE\.m2\repository\com\h2database\h2" -Recurse -Filter "h2-*.jar" |
    Where-Object { $_.Name -notlike "*-sources.jar" -and $_.Name -notlike "*-javadoc.jar" }
$h2 = $h2 | Sort-Object { [version]($_.BaseName -replace "^h2-", "") } | Select-Object -Last 1
if (-not $h2) {
    throw "Не найден H2 в локальном Maven-репозитории"
}
& java -cp "$($jar.FullName);$($gson.FullName);$($h2.FullName)" org.fxstudy.oraclefx.utils.DistributionSmoke
if ($LASTEXITCODE -ne 0) {
    throw "DistributionSmoke завершился с ошибкой"
}

$exe = "target\installer\OracleFX\OracleFX.exe"
if (-not (Test-Path $exe)) {
    throw "Не найден упакованный образ: $exe"
}
$packagedRuntimeJava = "target\installer\OracleFX\runtime\bin\java.exe"
if (-not (Test-Path $packagedRuntimeJava)) {
    throw "Не найден runtime упакованного приложения: $packagedRuntimeJava"
}
$packagedModules = & $packagedRuntimeJava --list-modules
if ($LASTEXITCODE -ne 0 -or -not ($packagedModules -match "javafx\.media")) {
    throw "В runtime упакованного приложения нет модуля javafx.media"
}
if (-not ($packagedModules -match "com\.h2database")) {
    throw "В runtime упакованного приложения нет модуля com.h2database"
}
if (-not ($packagedModules -match "org\.fxstudy\.oraclefx")) {
    throw "В runtime упакованного приложения нет модуля org.fxstudy.oraclefx"
}
& $packagedRuntimeJava -m org.fxstudy.oraclefx/org.fxstudy.oraclefx.utils.DistributionSmoke
if ($LASTEXITCODE -ne 0) {
    throw "DistributionSmoke в runtime упакованного приложения завершился с ошибкой"
}
New-Item -ItemType Directory -Force -Path "target\dist-check" | Out-Null
$outLog = (Join-Path $root "target\dist-check\app-out.log")
$errLog = (Join-Path $root "target\dist-check\app-err.log")
$previousAudioDisabled = $env:ORACLEFX_AUDIO_DISABLED
$env:ORACLEFX_AUDIO_DISABLED = "1"
try {
    $process = Start-Process -FilePath $exe -PassThru -WindowStyle Hidden -RedirectStandardOutput $outLog -RedirectStandardError $errLog
} finally {
    if ($null -eq $previousAudioDisabled) {
        Remove-Item Env:ORACLEFX_AUDIO_DISABLED -ErrorAction SilentlyContinue
    } else {
        $env:ORACLEFX_AUDIO_DISABLED = $previousAudioDisabled
    }
}
Start-Sleep -Seconds 8
if ($process.HasExited) {
    $errText = if (Test-Path $errLog) { Get-Content $errLog -Raw } else { "" }
    throw "Упакованное приложение завершилось сразу (exit $($process.ExitCode)):`n$errText"
}
Stop-Process -Id $process.Id -Force
$errText = if (Test-Path $errLog) { Get-Content $errLog -Raw } else { "" }
if ($errText -match "Exception in thread|Caused by:|java\.lang\.[A-Za-z]+Exception") {
    throw "В stderr упакованного приложения есть ошибки:`n$errText"
}

Write-Host "Distribution smoke OK: $($jar.Name), jlink и упакованное приложение"
