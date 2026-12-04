param(
    [switch]$SkipTests
)

$ErrorActionPreference = "Stop"
$ProjectRoot = Split-Path -Parent $PSScriptRoot
Set-Location $ProjectRoot

function Find-JPackage {
    $cmd = Get-Command jpackage -ErrorAction SilentlyContinue
    if ($cmd) { return $cmd.Source }

    $candidates = Get-ChildItem "C:\Program Files\Java\*\bin\jpackage.exe" -ErrorAction SilentlyContinue |
        Sort-Object FullName -Descending
    if ($candidates) { return $candidates[0].FullName }

    throw "jpackage.exe tidak ditemukan. Pastikan JDK 17+ terpasang."
}

$jpackage = Find-JPackage
Write-Host "Menggunakan jpackage: $jpackage"

$mvnArgs = @("clean")
if (-not $SkipTests) {
    $mvnArgs += "test"
}
$mvnArgs += "package"

Write-Host "Menjalankan: mvn $($mvnArgs -join ' ')"
& mvn @mvnArgs
if ($LASTEXITCODE -ne 0) {
    throw "Maven build gagal dengan exit code $LASTEXITCODE"
}

$inputDir = Join-Path $ProjectRoot "target\jpackage-input"
$distDir = Join-Path $ProjectRoot "dist"
$appImageDir = Join-Path $distDir "RuangTugas"

if (Test-Path $inputDir) { Remove-Item $inputDir -Recurse -Force }
if (Test-Path $appImageDir) { Remove-Item $appImageDir -Recurse -Force }

New-Item -ItemType Directory -Path $inputDir -Force | Out-Null
New-Item -ItemType Directory -Path $distDir -Force | Out-Null

Copy-Item (Join-Path $ProjectRoot "target\RuangTugas-1.0.0.jar") -Destination $inputDir
Copy-Item (Join-Path $ProjectRoot "target\libs") -Destination (Join-Path $inputDir "libs") -Recurse

$modules = @(
    "java.base",
    "java.compiler",
    "java.desktop",
    "java.instrument",
    "java.logging",
    "java.management",
    "java.naming",
    "java.prefs",
    "java.rmi",
    "java.scripting",
    "java.sql",
    "java.sql.rowset",
    "java.transaction.xa",
    "java.xml",
    "jdk.charsets",
    "jdk.crypto.ec",
    "jdk.jfr",
    "jdk.unsupported"
) -join ","

$iconPath = Join-Path $ProjectRoot "src\main\resources\icons\ruangtugas.ico"

$commonArgs = @(
    "--name", "RuangTugas",
    "--app-version", "1.0.0",
    "--vendor", "Muhammad Rafi Baihaqi",
    "--description", "RuangTugas - Aplikasi Desktop Manajemen Tugas Mahasiswa",
    "--input", $inputDir,
    "--main-jar", "RuangTugas-1.0.0.jar",
    "--main-class", "ruangtugas.RuangTugas",
    "--add-modules", $modules,
    "--icon", $iconPath,
    "--dest", $distDir
)

Write-Host "Membangun Windows app-image (RuangTugas.exe)..."
& $jpackage --type app-image @commonArgs
if ($LASTEXITCODE -ne 0) {
    throw "jpackage app-image gagal dengan exit code $LASTEXITCODE"
}

$portableZip = Join-Path $distDir "RuangTugas-1.0.0-Windows-Portable.zip"
if (Test-Path $portableZip) { Remove-Item $portableZip -Force }
Compress-Archive -Path $appImageDir -DestinationPath $portableZip
Write-Host "Portable ZIP dibuat: $portableZip"

$hasWix = (Get-Command wix -ErrorAction SilentlyContinue) -or (
    (Get-Command candle -ErrorAction SilentlyContinue) -and (Get-Command light -ErrorAction SilentlyContinue)
)

if ($hasWix) {
    $exeInstaller = Join-Path $distDir "RuangTugas-1.0.0.exe"
    if (Test-Path $exeInstaller) { Remove-Item $exeInstaller -Force }
    Write-Host "WiX Toolset terdeteksi. Membangun Windows installer (.exe)..."
    & $jpackage --type exe @commonArgs --win-dir-chooser --win-menu --win-menu-group "RuangTugas" --win-shortcut
    if ($LASTEXITCODE -ne 0) {
        throw "jpackage exe installer gagal dengan exit code $LASTEXITCODE"
    }
    Write-Host "Installer Windows dibuat: $exeInstaller"
} else {
    Write-Host "CATATAN: WiX Toolset tidak terpasang, sehingga installer setup (--type exe) dilewati."
    Write-Host "Aplikasi siap pakai tetap tersedia di: $appImageDir\RuangTugas.exe"
    Write-Host "Untuk membuat installer setup (.exe), pasang WiX Toolset lalu jalankan ulang skrip ini."
}
