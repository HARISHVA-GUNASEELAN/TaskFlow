@echo off
title TaskFlow - Task Execution Engine

cd /d "%~dp0"

echo ========================================
echo             TaskFlow
echo   Multithreaded Task Execution Engine
echo ========================================
echo.

where java >nul 2>&1

if errorlevel 1 (
    echo ERROR: Java is not installed or configured.
    echo Please install Java 25 or newer.
    pause
    exit /b 1
)

if not exist "target\taskflow-1.0.0.jar" (
    echo ERROR: TaskFlow JAR file not found.
    echo Run mvn clean package before launching.
    pause
    exit /b 1
)

echo Starting TaskFlow...
echo.

java -jar "target\taskflow-1.0.0.jar"

if errorlevel 1 (
    echo.
    echo TaskFlow failed to launch.
    echo Verify that Java 25 or newer is installed.
    pause
    exit /b 1
)

exit /b 0
