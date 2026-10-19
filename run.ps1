# FORNEX PowerShell Launcher
$ErrorActionPreference = "Stop"
Set-Location -Path $PSScriptRoot

$javaBin = "C:\Users\kavya\.gemini\antigravity\scratch\jdk-17\jdk-17.0.20.1+1\bin\java.exe"
if (-not (Test-Path $javaBin)) {
    $javaBin = "java"
}

Write-Host "=======================================================================" -ForegroundColor Cyan
Write-Host "  Launching FORNEX - Cyber Crime Investigation & Evidence Management   " -ForegroundColor Green
Write-Host "=======================================================================" -ForegroundColor Cyan

& $javaBin -cp "bin;lib/*" com.fornex.Main
