$ErrorActionPreference = 'Stop'
Set-Location -LiteralPath $PSScriptRoot
if (Get-Process FightGame -ErrorAction SilentlyContinue) {
    throw '请先关闭正在运行的 FightGame，再重新打包。'
}

# 优先使用本机配置的 JDK，也支持 IDEA 下载的 JDK 和当前电脑的安装目录。
$bins = @()
if ($env:JAVA_HOME) { $bins += Join-Path $env:JAVA_HOME 'bin' }
$bins += (Get-Command javac.exe -All -ErrorAction SilentlyContinue).Source | ForEach-Object { if ($_) { Split-Path $_ } }
$bins += Get-Item "$HOME/.jdks/*/bin", "$env:ProgramFiles/Java/*/bin", "$HOME/Documents/Codex/*/*/outputs/jdk/*/bin" -ErrorAction SilentlyContinue |
    Sort-Object FullName -Descending | Select-Object -ExpandProperty FullName
$bin = $bins | Where-Object {
    $_ -and (Test-Path "$_/javac.exe") -and (Test-Path "$_/jar.exe") -and (Test-Path "$_/jpackage.exe")
} | Select-Object -First 1
if (!$bin) { throw '找不到完整的 JDK，请将 JAVA_HOME 设置为 JDK 安装目录。' }
Write-Host "JDK: $bin"
$build = Join-Path $PSScriptRoot ("out/build-" + [guid]::NewGuid())
New-Item -ItemType Directory "$build/input" | Out-Null
try {
    Write-Host '[1/4] 编译游戏源码'
    & "$bin/javac.exe" -encoding UTF-8 -d "$build/classes" -sourcepath src src/DesktopGame.java
    if ($LASTEXITCODE) { throw '编译失败，请检查上面的 Java 错误。' }
    Write-Host '[2/4] 生成 game.jar'
    & "$bin/jar.exe" --create --file "$build/input/game.jar" -C "$build/classes" .
    if ($LASTEXITCODE) { throw '生成 JAR 失败。' }
    Write-Host '[3/4] 生成 EXE 和 Java 运行环境，请稍候'
    & "$bin/jpackage.exe" --type app-image --name FightGame --input "$build/input" --main-jar game.jar --main-class DesktopGame --add-modules java.desktop,java.sql --dest $build
    if ($LASTEXITCODE) { throw '生成 Windows 程序失败。' }
    Write-Host '[4/4] 压缩并更新发布文件'
    & "$bin/jar.exe" --create --no-manifest --file "$build/FightGame-Windows.zip" -C $build FightGame
    if ($LASTEXITCODE) { throw '生成 ZIP 失败。' }
    Copy-Item -LiteralPath "$build/FightGame" -Destination out -Recurse -Force
    Copy-Item -LiteralPath "$build/FightGame-Windows.zip" -Destination out -Force
    Write-Host "打包成功！`n运行游戏：$PSScriptRoot\out\FightGame\FightGame.exe`n分享文件：$PSScriptRoot\out\FightGame-Windows.zip" -ForegroundColor Green
} finally {
    # 仅清理本次创建的临时编译目录。
    if ((Split-Path $build -Parent) -eq (Join-Path $PSScriptRoot 'out') -and (Split-Path $build -Leaf) -match '^build-[a-f0-9-]{36}$') {
        Remove-Item -LiteralPath $build -Recurse -Force
    }
}
