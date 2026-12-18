@echo off
setlocal
cd /d "%~dp0"
"runtime\bin\java.exe" -cp "classes;lib.jar" Passo
if errorlevel 1 pause
