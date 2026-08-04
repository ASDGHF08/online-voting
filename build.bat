@echo off
:: ============================================================
::  Online Voting Management System — Windows Build Script
::  Database: PostgreSQL
::  Usage: Double-click build.bat  OR  run from cmd/PowerShell
:: ============================================================

setlocal

set PROJECT_ROOT=%~dp0
set SRC=%PROJECT_ROOT%src
set OUT=%PROJECT_ROOT%out
set LIB=%PROJECT_ROOT%lib
set JAR_NAME=VotingSystem.jar
set MAIN_CLASS=votingsystem.Main

echo.
echo  ================================================
echo   Online Voting Management System — Build Script
echo  ================================================
echo.

:: ── 1. Check Java ────────────────────────────────────────────
where javac >nul 2>&1
if errorlevel 1 (
    echo  [ERROR] javac not found. Please install JDK 11+ and add it to PATH.
    pause
    exit /b 1
)
echo  [OK] Java compiler found.

:: ── 2. Check for PostgreSQL JDBC driver ──────────────────────
if not exist "%LIB%\*.jar" (
    echo.
    echo  [WARNING] No .jar found in lib\
    echo  Please download the PostgreSQL JDBC driver from:
    echo  https://jdbc.postgresql.org/download/
    echo  and place postgresql-*.jar in the lib\ folder, then re-run.
    echo.
    pause
    exit /b 1
)
echo  [OK] PostgreSQL JDBC driver jar found in lib\

:: ── 3. Clean output directory ────────────────────────────────
if exist "%OUT%" (
    rmdir /s /q "%OUT%"
)
mkdir "%OUT%"
echo  [OK] Output directory ready: out\

:: ── 4. Collect all .java source files ────────────────────────
set SOURCES_FILE=%PROJECT_ROOT%sources.txt
if exist "%SOURCES_FILE%" del "%SOURCES_FILE%"

for /r "%SRC%" %%f in (*.java) do echo %%f >> "%SOURCES_FILE%"
echo  [OK] Source files listed.

:: ── 5. Compile ───────────────────────────────────────────────
echo.
echo  Compiling sources...
javac -encoding UTF-8 -cp "%LIB%\*" -d "%OUT%" @"%SOURCES_FILE%"

if errorlevel 1 (
    echo.
    echo  [ERROR] Compilation failed. Fix the errors above and try again.
    del "%SOURCES_FILE%"
    pause
    exit /b 1
)
del "%SOURCES_FILE%"
echo  [OK] Compilation successful.

:: ── 6. Package into runnable JAR ─────────────────────────────
echo.
echo  Packaging into %JAR_NAME% ...

for %%f in ("%LIB%\*.jar") do set CONNECTOR_JAR=%%~nxf

(
    echo Manifest-Version: 1.0
    echo Main-Class: %MAIN_CLASS%
    echo Class-Path: lib/%CONNECTOR_JAR%
) > "%PROJECT_ROOT%MANIFEST.MF"

jar cfm "%PROJECT_ROOT%%JAR_NAME%" "%PROJECT_ROOT%MANIFEST.MF" -C "%OUT%" .
del "%PROJECT_ROOT%MANIFEST.MF"

if errorlevel 1 (
    echo  [ERROR] JAR packaging failed.
    pause
    exit /b 1
)
echo  [OK] %JAR_NAME% created.

:: ── 7. Done ──────────────────────────────────────────────────
echo.
echo  ================================================
echo   Build complete!
echo.
echo   To run the application:
echo     java -cp "%JAR_NAME%;lib\%CONNECTOR_JAR%"  %MAIN_CLASS%
echo.
echo   Or simply double-click run.bat
echo  ================================================
echo.
pause
endlocal
