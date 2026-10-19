@echo off
title FORNEX - Cyber Crime Investigation and Evidence Management System
echo =======================================================================
echo   Launching FORNEX: Cyber Crime Investigation System...
echo =======================================================================

set JAVA_BIN=C:\Users\kavya\.gemini\antigravity\scratch\jdk-17\jdk-17.0.20.1+1\bin\java.exe
if not exist "%JAVA_BIN%" (
    set JAVA_BIN=java
)

"%JAVA_BIN%" -cp "bin;lib\*" com.fornex.Main
pause
