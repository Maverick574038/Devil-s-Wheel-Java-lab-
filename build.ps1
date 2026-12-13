$ErrorActionPreference = 'Stop'
Set-Location -LiteralPath $PSScriptRoot

$javac = if ($env:JAVA_HOME) { Join-Path $env:JAVA_HOME 'bin\javac.exe' } else { 'javac' }
$jarTool = if ($env:JAVA_HOME) { Join-Path $env:JAVA_HOME 'bin\jar.exe' } else { 'jar' }

# 每次使用独立的编译目录，成功后再替换整合版 JAR。
$stage = Join-Path 'target' ([guid]::NewGuid().ToString())
$classes = Join-Path $stage 'classes'
$newJar = Join-Path $stage 'buckshot.jar'
New-Item -ItemType Directory -Force -Path $classes | Out-Null
try {
    $files = @(Get-ChildItem -Recurse -File -Filter *.java 'src\main\java' | ForEach-Object { $_.FullName })
    & $javac --release 17 -encoding UTF-8 -d $classes @files
    if ($LASTEXITCODE -ne 0) { throw '编译失败，请确认已安装 JDK 17 或更高版本。' }

    & $jarTool --create --file $newJar --main-class com.team.buckshot.GameApplication -C $classes . -C src/main/resources .
    if ($LASTEXITCODE -ne 0) { throw '打包失败。' }
    Move-Item -LiteralPath $newJar -Destination 'target\buckshot.jar' -Force
} finally {
    Remove-Item -LiteralPath $stage -Recurse -Force
}
Write-Host '构建完成。运行 run.bat 启动整合版。'
