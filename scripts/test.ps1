$ErrorActionPreference = 'Stop'
& (Join-Path $PSScriptRoot 'build.ps1')
$projectRoot = Split-Path -Parent $PSScriptRoot
Push-Location -LiteralPath $projectRoot
try {
    $javaCommand = if ($env:JAVA_HOME) { Join-Path $env:JAVA_HOME 'bin/java.exe' } else { 'java' }
    & $javaCommand '-Dfile.encoding=UTF-8' '-Dstdout.encoding=UTF-8' '-Dstderr.encoding=UTF-8' '-Djava.awt.headless=true' -cp 'build/classes;build/test-classes' edu.campus.maintenance.test.AllTests
    if ($LASTEXITCODE -ne 0) { throw 'Tests failed' }
    & $javaCommand '-Dstdout.encoding=UTF-8' -jar build/campus-maintenance-system.jar --check
    if ($LASTEXITCODE -ne 0) { throw 'Application bootstrap failed' }
} finally { Pop-Location }
