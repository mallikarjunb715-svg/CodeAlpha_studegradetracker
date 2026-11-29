@echo off
title Student Grade Tracker Web Application
echo ==================================================================
echo   STUDENT GRADE TRACKER - STARTING WEB APPLICATION
echo ==================================================================
echo.
echo [1/2] Compiling and starting Backend Server on http://localhost:8080 ...
cd /d "%~dp0"
javac Server.java
if %errorlevel% neq 0 (
    echo [ERROR] Java compiler failed. Please make sure Java JDK is installed.
    pause
    exit /b %errorlevel%
)

echo [2/2] Opening Web Dashboard in your browser...
start "" "http://localhost:8080/index.html"

echo.
echo ==================================================================
echo   Server is running on http://localhost:8080
echo   Press Ctrl + C to stop the server anytime.
echo ==================================================================
echo.
java Server
pause
