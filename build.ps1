$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot

$javac = if ($env:JAVA_HOME) { Join-Path $env:JAVA_HOME 'bin\javac.exe' } else { 'javac' }
$jarTool = if ($env:JAVA_HOME) { Join-Path $env:JAVA_HOME 'bin\jar.exe' } else { 'jar' }

if (Test-Path build) { Remove-Item -Recurse -Force build }
New-Item -ItemType Directory build\classes | Out-Null

$files = Get-ChildItem -Recurse -Filter *.java 'src\main\java' | ForEach-Object { $_.FullName }
& $javac -encoding UTF-8 -d 'build\classes' @files
if ($LASTEXITCODE -ne 0) { throw '编译失败：请确认已安装 JDK 17 或更高版本。' }

& $jarTool --create --file 'demon-roulette.jar' --main-class demonroulette.Main -C 'build\classes' .
if ($LASTEXITCODE -ne 0) { throw '打包失败。' }

Write-Host '构建完成：demon-roulette.jar'
Write-Host '运行：run.bat'