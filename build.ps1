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
    # 部分 Windows JDK 17 会把项目绝对路径中的中文转换成问号。
    # 从项目根目录传递相对路径，避免把项目目录名交给 javac。
    $sourceRoot = 'src\main\java'
    $files = @(Get-ChildItem -LiteralPath $sourceRoot -Recurse -File -Name -Filter '*.java' |
        ForEach-Object { Join-Path $sourceRoot $_ })
    & $javac --release 17 -encoding UTF-8 -d $classes @files
    if ($LASTEXITCODE -ne 0) { throw '编译失败，请确认已安装 JDK 17 或更高版本。' }

    & $jarTool --create --file $newJar --main-class com.team.buckshot.GameApplication -C $classes . -C src/main/resources .
    if ($LASTEXITCODE -ne 0) { throw '打包失败。' }
    Move-Item -LiteralPath $newJar -Destination 'target\buckshot.jar' -Force
} finally {
    Remove-Item -LiteralPath $stage -Recurse -Force
}
Write-Host '构建完成。运行 run.bat 启动整合版。'
