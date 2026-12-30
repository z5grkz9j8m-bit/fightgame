$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot
$build = "out/build-" + [guid]::NewGuid()
New-Item -ItemType Directory "$build/input" | Out-Null
javac -encoding UTF-8 -d "$build/classes" -sourcepath src src/DesktopGame.java
if ($LASTEXITCODE) { throw "Compilation failed" }
jar --create --file "$build/input/game.jar" -C "$build/classes" .
if ($LASTEXITCODE) { throw "Jar failed" }
jpackage --type app-image --name FightGame --input "$build/input" --main-jar game.jar --main-class DesktopGame --add-modules java.desktop,java.sql --dest $build
if ($LASTEXITCODE) { throw "Packaging failed" }
Copy-Item "$build/FightGame" out -Recurse -Force
