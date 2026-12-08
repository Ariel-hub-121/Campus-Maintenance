param([Parameter(ValueFromRemainingArguments=$true)][string[]]$AppArgs)
$ErrorActionPreference = 'Stop'
$projectRoot = Split-Path -Parent $PSScriptRoot
if (-not (Test-Path -LiteralPath (Join-Path $projectRoot 'build/campus-maintenance-system.jar'))) {
    & (Join-Path $PSScriptRoot 'build.ps1')
}
Push-Location -LiteralPath $projectRoot
try {
    $javaCommand = if ($env:JAVA_HOME) { Join-Path $env:JAVA_HOME 'bin/java.exe' } else { 'java' }
    & $javaCommand '-Dfile.encoding=UTF-8' '-Dstdout.encoding=UTF-8' '-Dstderr.encoding=UTF-8' -jar build/campus-maintenance-system.jar @AppArgs
    if ($LASTEXITCODE -ne 0) { throw 'Application exited with an error' }
} finally { Pop-Location }
