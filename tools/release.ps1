<#
.SYNOPSIS
  Baut, signiert und veröffentlicht ein Release der App (ADR 0010).

.DESCRIPTION
  Ablauf:
    1. Prüft: sauberer Arbeitsstand auf main, alles gepusht, gh angemeldet, Tag noch frei,
       versionCode größer als beim letzten Release.
    2. Stoppt die Gradle-Daemons, löscht androidApp/build (OneDrive sperrt dort sonst gern Dateien),
       führt die Tests aus und baut das Release-APK (signiert mit dem einen Schlüssel aus
       ~/.gradle/gradle.properties).
    3. Prüft die Signatur mit apksigner und legt das APK (Variante "github") als dist/christa-X.Y.Z.apk ab,
       dazu das Bundle der Variante "store" als dist/christa-X.Y.Z-store.aab für die Play Console (ADR 0034).
    4. Nach Rückfrage (oder sofort mit -Yes): Tag vX.Y.Z setzen und pushen, GitHub-Release mit dem APK
       anlegen. Die Beschreibung geht immer als Datei an gh (--notes-file), damit Anführungszeichen und
       Umlaute unter Windows PowerShell 5.1 heil ankommen.

  Version und versionCode stehen in androidApp/build.gradle.kts (versionName, versionCode).
  Vor einem Release beide erhöhen und committen.

.PARAMETER DryRun
  Nur prüfen und bauen, nichts taggen oder veröffentlichen.

.PARAMETER Notes
  Text für die Release-Beschreibung (sonst ein kurzer Standardtext).

.PARAMETER NotesFile
  Datei mit der Release-Beschreibung (Markdown, UTF-8). Hat Vorrang vor -Notes.

.PARAMETER Yes
  Ohne Rückfrage veröffentlichen, z. B. wenn das Skript ohne Terminal läuft.

.EXAMPLE
  powershell -ExecutionPolicy Bypass -File tools\release.ps1 -DryRun
  powershell -ExecutionPolicy Bypass -File tools\release.ps1 -Notes "Erste Version für den Test auf dem Tablet."
  powershell -ExecutionPolicy Bypass -File tools\release.ps1 -NotesFile notes.md -Yes
#>
param(
    [switch]$DryRun,
    [string]$Notes = "",
    [string]$NotesFile = "",
    [switch]$Yes
)

$ErrorActionPreference = "Stop"
$root = Split-Path -Parent $PSScriptRoot
Set-Location $root

function Stop-Release([string]$msg) {
    Write-Host ""
    Write-Host "ABBRUCH: $msg" -ForegroundColor Red
    exit 1
}

function Invoke-Native([string]$exe, [string[]]$arguments) {
    & $exe @arguments
    if ($LASTEXITCODE -ne 0) { Stop-Release "$exe $($arguments -join ' ') ist fehlgeschlagen (Exit $LASTEXITCODE)." }
}

# ---- Java aus Android Studio, falls JAVA_HOME fehlt ----
if (-not $env:JAVA_HOME) {
    $jbr = "C:\Program Files\Android\Android Studio\jbr"
    if (Test-Path $jbr) { $env:JAVA_HOME = $jbr } else { Stop-Release "JAVA_HOME ist nicht gesetzt." }
}

# ---- Version lesen ----
$gradleFile = Get-Content "androidApp\build.gradle.kts" -Raw -Encoding UTF8
if ($gradleFile -notmatch 'versionName\s*=\s*"(\d+\.\d+\.\d+)"') { Stop-Release "versionName (X.Y.Z) nicht gefunden." }
$version = $Matches[1]
if ($gradleFile -notmatch 'versionCode\s*=\s*(\d+)') { Stop-Release "versionCode nicht gefunden." }
$code = [int]$Matches[1]
$tag = "v$version"
Write-Host "Release $tag (versionCode $code)" -ForegroundColor Cyan

# ---- Git prüfen ----
$branch = (git rev-parse --abbrev-ref HEAD).Trim()
if ($branch -ne "main") { Stop-Release "Releases nur von main (aktuell: $branch)." }
if (git status --porcelain) { Stop-Release "Es gibt nicht committete Änderungen." }
git fetch --quiet origin main --tags
if ($LASTEXITCODE -ne 0) { Stop-Release "git fetch fehlgeschlagen (Netz? Anmeldung?)." }
$ahead = [int](git rev-list --count origin/main..HEAD)
$behind = [int](git rev-list --count HEAD..origin/main)
if ($ahead -gt 0) { Stop-Release "main ist $ahead Commits voraus. Erst 'git push' ausführen, damit das Release zum veröffentlichten Code passt." }
if ($behind -gt 0) { Stop-Release "main ist $behind Commits hinter origin/main. Erst 'git pull'." }
if (git tag --list $tag) { Stop-Release "Tag $tag gibt es schon. versionName in androidApp/build.gradle.kts erhöhen." }

# ---- Beschreibung prüfen ----
if ($NotesFile -and -not (Test-Path $NotesFile)) { Stop-Release "Datei für die Beschreibung nicht gefunden: $NotesFile" }

# ---- gh prüfen (auch wenn der Installationsordner nicht im PATH steht) ----
$ghDir = "C:\Program Files\GitHub CLI"
if (-not (Get-Command gh -ErrorAction SilentlyContinue) -and (Test-Path "$ghDir\gh.exe")) { $env:Path = "$ghDir;$env:Path" }
if (-not (Get-Command gh -ErrorAction SilentlyContinue)) {
    Stop-Release "GitHub CLI 'gh' fehlt. Installieren mit: winget install GitHub.cli  (danach: gh auth login)"
}
gh auth status *> $null
if ($LASTEXITCODE -ne 0) { Stop-Release "gh ist nicht angemeldet. Bitte 'gh auth login' ausführen." }

# versionCode muss streng steigen (ADR 0010): mit dem letzten Release-Tag vergleichen.
$lastTag = git tag --list "v*" --sort=-v:refname | Select-Object -First 1
if ($lastTag) {
    $oldGradle = git show "${lastTag}:androidApp/build.gradle.kts" 2>$null
    if ($oldGradle -and (($oldGradle -join "`n") -match 'versionCode\s*=\s*(\d+)')) {
        if ($code -le [int]$Matches[1]) { Stop-Release "versionCode $code ist nicht größer als bei $lastTag ($($Matches[1]))." }
    }
}

# ---- Testen und bauen ----
Write-Host "Gradle-Daemons stoppen, androidApp/build löschen ..." -ForegroundColor Cyan
& .\gradlew.bat --stop | Out-Null
Start-Sleep -Seconds 2
if (Test-Path "androidApp\build") {
    try { Remove-Item -Recurse -Force "androidApp\build" -ErrorAction Stop }
    catch { Stop-Release "androidApp\build ließ sich nicht löschen (OneDrive oder Android Studio greift darauf zu?): $_" }
}
Write-Host "Tests und Release-Build ..." -ForegroundColor Cyan
# Variante "github" als APK fürs GitHub-Release, Variante "store" als AAB für den Play Store (ADR 0034).
Invoke-Native ".\gradlew.bat" @("--console=plain", ":shared:desktopTest", ":androidApp:assembleGithubRelease", ":androidApp:bundleStoreRelease")
$apk = "androidApp\build\outputs\apk\github\release\androidApp-github-release.apk"
if (-not (Test-Path $apk)) { Stop-Release "Release-APK nicht gefunden: $apk" }
$aab = "androidApp\build\outputs\bundle\storeRelease\androidApp-store-release.aab"
if (-not (Test-Path $aab)) { Stop-Release "Store-Bundle nicht gefunden: $aab" }

# ---- Signatur prüfen ----
$sdk = $env:ANDROID_HOME
if (-not $sdk -and (Test-Path "local.properties")) {
    $line = Select-String -Path "local.properties" -Pattern '^sdk\.dir=(.*)$' | Select-Object -First 1
    if ($line) { $sdk = $line.Matches[0].Groups[1].Value -replace '\\:', ':' -replace '\\\\', '\' }
}
if (-not $sdk) { $sdk = "$env:LOCALAPPDATA\Android\Sdk" }
$buildTools = Get-ChildItem "$sdk\build-tools" -Directory | Sort-Object { [version]($_.Name -replace '[^\d.].*$', '') } | Select-Object -Last 1
if (-not $buildTools) { Stop-Release "Android build-tools nicht gefunden unter $sdk." }
Write-Host "Signatur:" -ForegroundColor Cyan
Invoke-Native "$($buildTools.FullName)\apksigner.bat" @("verify", "--print-certs", $apk)

New-Item -ItemType Directory -Force "dist" | Out-Null
$out = "dist\christa-$version.apk"
Copy-Item $apk $out -Force
$size = [math]::Round((Get-Item $out).Length / 1MB, 1)
Write-Host "APK: $out ($size MB)" -ForegroundColor Green
# Das Bundle kommt nicht ins GitHub-Release, es wird von Hand in der Play Console hochgeladen.
$outAab = "dist\christa-$version-store.aab"
Copy-Item $aab $outAab -Force
Write-Host "Store-Bundle (Play Console): $outAab" -ForegroundColor Green

if ($DryRun) {
    Write-Host "Probelauf: nichts getaggt, nichts veröffentlicht." -ForegroundColor Yellow
    exit 0
}

# ---- Veröffentlichen ----
Write-Host ""
Write-Host "Das Release $tag wird ÖFFENTLICH auf GitHub angelegt (Repository awalt1/christa)." -ForegroundColor Yellow
if (-not $Yes) {
    $answer = Read-Host "Fortfahren? (ja/nein)"
    if ($answer -ne "ja") { Stop-Release "Vom Benutzer abgebrochen." }
}

# Beschreibung immer als Datei übergeben (UTF-8 ohne BOM): Windows PowerShell 5.1 zerlegt Argumente mit
# Anführungszeichen sonst falsch.
if ($NotesFile) {
    $notesPath = (Resolve-Path $NotesFile).Path
} else {
    if (-not $Notes) { $Notes = "christa $version`n`nInstallation: APK auf das Tablet laden und öffnen, oder in der App unter Optionen > Info > Nach Update suchen." }
    $notesPath = Join-Path $env:TEMP "christa-release-notes-$version.md"
    [System.IO.File]::WriteAllText($notesPath, $Notes, (New-Object System.Text.UTF8Encoding($false)))
}
Invoke-Native "git" @("tag", "-a", $tag, "-m", "christa $version")
Invoke-Native "git" @("push", "origin", $tag)
Invoke-Native "gh" @("release", "create", $tag, $out, "--title", "christa $version", "--notes-file", $notesPath)
Write-Host "Fertig: Release $tag veröffentlicht." -ForegroundColor Green
