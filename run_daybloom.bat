@echo off
cd /d "%~dp0"
echo Compiling DayBloom...
javac DayBloom.java
if errorlevel 1 (
    echo.
    echo Compilation failed. Check the error above.
    pause
    exit /b 1
)
echo Starting DayBloom...
java DayBloom
