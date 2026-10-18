@echo off
title FORNEX - Cyber Crime Investigation and Evidence Management System
echo =======================================================================
echo   FORNEX: Cyber Crime Investigation and Evidence Management System
echo   Compiling and Launching Application...
echo =======================================================================

REM Set Java paths - checks scratch JDK first, then system path
set JAVAC_BIN=C:\Users\kavya\.gemini\antigravity\scratch\jdk-17\jdk-17.0.20.1+1\bin\javac.exe
set JAVA_BIN=C:\Users\kavya\.gemini\antigravity\scratch\jdk-17\jdk-17.0.20.1+1\bin\java.exe

if not exist "%JAVAC_BIN%" (
    set JAVAC_BIN=javac
    set JAVA_BIN=java
)

if not exist "bin" mkdir bin

echo [1/2] Compiling Java source files...
dir /s /b src\*.java > sources.txt
"%JAVAC_BIN%" -encoding UTF-8 -d bin -cp "lib\*" @sources.txt
del sources.txt

if %ERRORLEVEL% NEQ 0 (
    echo [ERROR] Compilation failed! Please check error output above.
    pause
    exit /b %ERRORLEVEL%
)

echo [2/2] Compilation successful. Launching FORNEX application...
"%JAVA_BIN%" -cp "bin;lib\*" com.fornex.Main

pause
