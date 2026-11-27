@echo off
title Wealthly - Personal Finance Manager
cd /d "%~dp0"

where javac >nul 2>nul
if errorlevel 1 (
    echo.
    echo  [!] Java JDK was not found on this computer.
    echo.
    echo  Please install it ^(free^) from:  https://adoptium.net
    echo  - Download the "Temurin JDK" for Windows ^(.msi^) and install it
    echo  - During install, make sure "Set JAVA_HOME" / "Add to PATH" is ticked
    echo  - Then close this window and double-click run.bat again
    echo.
    pause
    exit /b
)

echo Compiling Wealthly...
if exist out rmdir /s /q out
javac -d out -sourcepath src src\wealthly\Main.java
if errorlevel 1 (
    echo.
    echo  [!] Compilation failed. See the errors above.
    pause
    exit /b
)

echo Starting Wealthly...
java -cp out wealthly.Main
