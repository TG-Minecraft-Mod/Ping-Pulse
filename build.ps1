# Builds the Ping Pulse jars into the jars folder. Needs a JDK 25 (JAVA_HOME or -Java).
# .\build.ps1                 all jars
# .\build.ps1 fabric-new      only that one
param([string[]]$Jars = @(), [string]$Java = $env:JAVA_HOME, [string]$Cache = $env:PING_PULSE_CACHE)
$ErrorActionPreference = 'Stop'
if (-not $Cache) { $Cache = Join-Path $PSScriptRoot 'build-cache' }
$libs = Join-Path $Cache 'libs'
$out = Join-Path $Cache 'classes-ping_pulse'
New-Item -ItemType Directory -Force $libs, $out | Out-Null
$need = @(
    'https://maven.fabricmc.net/net/fabricmc/mapping-io/0.8.0/mapping-io-0.8.0.jar',
    'https://maven.fabricmc.net/net/fabricmc/tiny-remapper/0.15.0/tiny-remapper-0.15.0.jar'
)
foreach ($a in 'asm', 'asm-analysis', 'asm-commons', 'asm-tree', 'asm-util') { $need += "https://repo1.maven.org/maven2/org/ow2/asm/$a/9.11/$a-9.11.jar" }
foreach ($u in $need) {
    $f = Join-Path $libs ($u -split '/')[-1]
    if (-not (Test-Path -LiteralPath $f)) { Invoke-WebRequest -UseBasicParsing $u -OutFile $f }
}
$cp = "$libs\*"
& "$Java\bin\javac.exe" -nowarn -cp $cp -d $out "$PSScriptRoot\build\Build.java" "$PSScriptRoot\build\LinkCheck.java"
if ($LASTEXITCODE) { exit 1 }
& "$Java\bin\java.exe" -cp "$out;$cp" Build $PSScriptRoot $Cache @Jars
exit $LASTEXITCODE
