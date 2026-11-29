# Student Grade Tracker Web Application Launcher
Set-Location -Path $PSScriptRoot

Write-Host "==================================================================" -ForegroundColor Cyan
Write-Host "   STUDENT GRADE TRACKER - STARTING WEB APPLICATION               " -ForegroundColor Cyan
Write-Host "==================================================================" -ForegroundColor Cyan

Write-Host "`n[1/2] Compiling and starting Backend Server on http://localhost:8080 ...`n" -ForegroundColor Yellow
javac Server.java
if ($LASTEXITCODE -ne 0) {
    Write-Host "[ERROR] Java compiler failed. Please make sure Java JDK is installed." -ForegroundColor Red
    pause
    exit $LASTEXITCODE
}

Write-Host "[2/2] Opening Web Dashboard in your browser..." -ForegroundColor Green
Start-Process "http://localhost:8080/index.html"

Write-Host "`n==================================================================" -ForegroundColor Cyan
Write-Host "   Server is running on http://localhost:8080                     " -ForegroundColor Green
Write-Host "   Press Ctrl + C to stop the server anytime.                     " -ForegroundColor Yellow
Write-Host "==================================================================`n" -ForegroundColor Cyan

java Server
