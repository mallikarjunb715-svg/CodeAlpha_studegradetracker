@echo off
title Student Grade Tracker Launcher
echo Starting Student Grade Tracker Server in a separate window...
cd /d "%~dp0"
start "Student Grade Tracker Server" cmd /k "javac Server.java && java Server"
timeout /t 2 >nul
start "" "http://localhost:8080/index.html"
exit
