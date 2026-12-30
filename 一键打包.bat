@echo off
setlocal
powershell.exe -NoProfile -ExecutionPolicy Bypass -File "%~dp0build.ps1"
set "result=%errorlevel%"
if not "%result%"=="0" echo Build failed. See the error above.
if /i not "%~1"=="--no-pause" pause
exit /b %result%
