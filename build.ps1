# Usage: .\build.ps1 [test]    Requires JDK 17+.
param([string]$Task = "")
$ErrorActionPreference = "Stop"
$ProgressPreference = "SilentlyContinue"
Set-Location $PSScriptRoot

$Maven = "https://repo1.maven.org/maven2"
$Antlr = "lib/antlr-4.13.2-complete.jar"
$AntlrSha256 = "eae2dfa119a64327444672aff63e9ec35a20180dc5b8090b7a6ab85125df4d76"
$Junit = "lib/junit-platform-console-standalone-1.10.2.jar"
$Sep = [IO.Path]::PathSeparator

function Fetch($Path, $Url) {
    if (Test-Path $Path) { return }
    New-Item -ItemType Directory -Force lib | Out-Null
    Write-Host "Downloading $Path"
    Invoke-WebRequest -UseBasicParsing -Uri $Url -OutFile "$Path.part"
    Move-Item "$Path.part" $Path
}

function Run($Command, [string[]]$Arguments) {
    & $Command @Arguments
    if ($LASTEXITCODE -ne 0) { throw "$Command failed with exit code $LASTEXITCODE" }
}

function Find-JarTool {
    $Command = Get-Command jar -ErrorAction SilentlyContinue
    if ($Command) { return $Command.Source }
    $ErrorActionPreference = "Continue"
    $Settings = & java -XshowSettings:properties -version 2>&1 | ForEach-Object { "$_" }
    foreach ($Line in $Settings) {
        if ($Line -match '^\s*java\.home\s*=\s*(.+?)\s*$') {
            foreach ($Name in "jar.exe", "jar") {
                $Path = Join-Path $Matches[1] "bin/$Name"
                if (Test-Path $Path) { return $Path }
            }
        }
    }
    throw "jar tool not found. Install a JDK 17+ (not a JRE)."
}

function Sources($Dirs) {
    Get-ChildItem $Dirs -Recurse -Filter *.java | ForEach-Object { (Resolve-Path -Relative $_.FullName) -replace '\\', '/' }
}

Fetch $Antlr "$Maven/org/antlr/antlr4/4.13.2/antlr4-4.13.2-complete.jar"
if ((Get-FileHash $Antlr -Algorithm SHA256).Hash -ne $AntlrSha256) { throw "Checksum mismatch: $Antlr" }

foreach ($Dir in "build", "dist") { if (Test-Path $Dir) { Remove-Item -Recurse -Force $Dir } }

function Generate($Package, $Grammar) {
    $Out = "$PSScriptRoot/build/generated/ASM_3osheet/ANTRL/$Package"
    New-Item -ItemType Directory -Force $Out | Out-Null
    Push-Location "src/main/java/ASM_3osheet/ANTRL/$Package"
    try {
        Run java @("-cp", "$PSScriptRoot/$Antlr", "org.antlr.v4.Tool", "-visitor",
            "-package", "ASM_3osheet.ANTRL.$Package", "-lib", $Out, "-o", $Out, "$Grammar.g4")
    } finally { Pop-Location }
}
Generate "Instruction" "Literals"
Generate "Instruction" "ASM"
Generate "PathVariable" "PathVariable"

New-Item -ItemType Directory -Force build/classes, dist | Out-Null
Run javac (@("-encoding", "utf-8", "--release", "17", "-cp", $Antlr, "-d", "build/classes") + (Sources "src/main/java", "build/generated"))

Set-Content build/manifest.txt "Class-Path: ../$Antlr" -Encoding ascii
Run (Find-JarTool) @("--create", "--file", "dist/asm-compiler.jar", "--main-class", "ASM_3osheet.App", "--manifest", "build/manifest.txt", "-C", "build/classes", ".")
Write-Host "Built dist/asm-compiler.jar"

if ($Task -eq "test") {
    $Url = "$Maven/org/junit/platform/junit-platform-console-standalone/1.10.2/junit-platform-console-standalone-1.10.2.jar"
    Fetch $Junit $Url
    $Expected = (New-Object Net.WebClient).DownloadString("$Url.sha1").Trim()
    if ((Get-FileHash $Junit -Algorithm SHA1).Hash -ne $Expected) { throw "Checksum mismatch: $Junit" }
    New-Item -ItemType Directory -Force build/test-classes | Out-Null
    Run javac (@("-encoding", "utf-8", "--release", "17", "-cp", "build/classes$Sep$Antlr$Sep$Junit", "-d", "build/test-classes") + (Sources "src/test/java"))
    Run java @("-jar", $Junit, "execute", "-cp", "build/classes$Sep$Antlr${Sep}build/test-classes", "--scan-classpath", "build/test-classes")
}
