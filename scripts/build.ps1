$ErrorActionPreference = 'Stop'
$projectRoot = Split-Path -Parent $PSScriptRoot
Push-Location -LiteralPath $projectRoot
try {
    $javacCommand = if ($env:JAVA_HOME) { Join-Path $env:JAVA_HOME 'bin/javac.exe' } else { 'javac' }
    $jarCommand = if ($env:JAVA_HOME) { Join-Path $env:JAVA_HOME 'bin/jar.exe' } else { 'jar' }
    # Remove stale .class files first, so a deleted or renamed source can never linger in the jar.
    foreach ($dir in 'build/classes','build/test-classes') {
        if (Test-Path -LiteralPath $dir) { Remove-Item -LiteralPath $dir -Recurse -Force }
    }
    New-Item -ItemType Directory -Force -Path 'build/classes','build/test-classes' | Out-Null
    $mainSources = Get-ChildItem -LiteralPath 'src/main/java' -Filter '*.java' -Recurse | ForEach-Object {
        '"' + $_.FullName.Substring($projectRoot.Length + 1).Replace('\','/') + '"'
    }
    $testSources = Get-ChildItem -LiteralPath 'src/test/java' -Filter '*.java' -Recurse | ForEach-Object {
        '"' + $_.FullName.Substring($projectRoot.Length + 1).Replace('\','/') + '"'
    }
    $utf8 = New-Object System.Text.UTF8Encoding($false)
    [System.IO.File]::WriteAllLines((Join-Path $projectRoot 'build/main-sources.txt'), [string[]]$mainSources, $utf8)
    [System.IO.File]::WriteAllLines((Join-Path $projectRoot 'build/test-sources.txt'), [string[]]$testSources, $utf8)
    & $javacCommand --release 21 -encoding UTF-8 -d build/classes '@build/main-sources.txt'
    if ($LASTEXITCODE -ne 0) { throw 'Main compilation failed' }
    & $javacCommand --release 21 -encoding UTF-8 -cp build/classes -d build/test-classes '@build/test-sources.txt'
    if ($LASTEXITCODE -ne 0) { throw 'Test compilation failed' }
    & $jarCommand --create --file build/campus-maintenance-system.jar --main-class edu.campus.maintenance.app.Main -C build/classes .
    if ($LASTEXITCODE -ne 0) { throw 'JAR packaging failed' }
    Write-Output 'BUILD_OK target=Java21 jar=build/campus-maintenance-system.jar'
} finally { Pop-Location }
