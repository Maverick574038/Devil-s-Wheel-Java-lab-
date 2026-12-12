$ErrorActionPreference = 'Stop'
Set-Location -LiteralPath $PSScriptRoot
$javac = if ($env:JAVA_HOME) { Join-Path $env:JAVA_HOME 'bin\javac.exe' } else { 'javac' }
$jarTool = if ($env:JAVA_HOME) { Join-Path $env:JAVA_HOME 'bin\jar.exe' } else { 'jar' }
$original = Join-Path $PSScriptRoot 'demon-roulette.jar'
$output = Join-Path $PSScriptRoot 'target\demon-roulette-records.jar'
$work = Join-Path $PSScriptRoot ('target\graphical-' + [guid]::NewGuid().ToString('N'))
New-Item -ItemType Directory -Path $work | Out-Null
try {
    & $javac --release 21 -encoding UTF-8 -cp $original -sourcepath 'src/main/java;src/graphical/java' -d $work 'src/graphical/java/com/team/buckshot/graphical/GraphicalGame.java'
    if ($LASTEXITCODE -ne 0) { throw 'Graphical build requires JDK 21 or higher.' }
    Push-Location -LiteralPath $work
    try {
        & $jarTool xf $original demonroulette
        if ($LASTEXITCODE -ne 0) { throw 'Missing graphical UI classes.' }
    } finally { Pop-Location }
    & $jarTool --create --file $output --main-class com.team.buckshot.graphical.GraphicalGame -C $work . -C src/main/resources images
    if ($LASTEXITCODE -ne 0) { throw 'Cannot package game. Close the running copy and retry.' }
    Write-Host "Built $output"
} finally {
    $resolved = (Resolve-Path -LiteralPath $work).Path
    if ((Split-Path -Parent $resolved) -eq (Join-Path $PSScriptRoot 'target') -and
        (Split-Path -Leaf $resolved) -match '^graphical-[0-9a-f]{32}$') {
        Remove-Item -LiteralPath $resolved -Recurse -Force
    }
}
