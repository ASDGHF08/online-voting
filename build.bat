@echo off
:: ============================================================
::  Online Voting Management System — Windows Build Script
::  Database: PostgreSQL
::  Features: Multiple Elections, Candidate Photos,
::            Audit Log, PDF (iText7), OTP Email (JavaMail)
:: ============================================================

setlocal

set PROJECT_ROOT=%~dp0
set SRC=%PROJECT_ROOT%src
set OUT=%PROJECT_ROOT%out
set LIB=%PROJECT_ROOT%lib
set JAR_NAME=VotingSystem.jar
set MAIN_CLASS=Main

echo.
echo  ================================================
echo   Online Voting Management System — Build Script
echo  ================================================
echo.

:: ── 1. Check Java ────────────────────────────────────────────
where javac >nul 2>&1
if errorlevel 1 (
    echo  [ERROR] javac not found. Install JDK 11+ and add to PATH.
    pause & exit /b 1
)
echo  [OK] Java found.

:: ── 2. Check required JARs ───────────────────────────────────
echo.
echo  Checking required JARs in lib\ ...

set MISSING=0

call :checkjar "postgresql-*.jar"   "https://jdbc.postgresql.org/download/"
call :checkjar "javax.mail*.jar"    "https://eclipse-ee4j.github.io/mail/"
call :checkjar "itext*.jar"         "https://mvnrepository.com/artifact/com.itextpdf/itext7-core"

if "%MISSING%"=="1" (
    echo.
    echo  [WARNING] Some JARs are missing. The app may not fully work.
    echo  See above for download links. Place all JARs in lib\
    echo.
)

:: ── 3. Clean output directory ────────────────────────────────
if exist "%OUT%" rmdir /s /q "%OUT%"
mkdir "%OUT%"
echo  [OK] Output directory ready.

:: ── 4. Collect source files ──────────────────────────────────
set SOURCES=%PROJECT_ROOT%sources.txt
if exist "%SOURCES%" del "%SOURCES%"
for /r "%SRC%" %%f in (*.java) do echo %%f >> "%SOURCES%"
echo  [OK] Source files listed.

:: ── 5. Compile ───────────────────────────────────────────────
echo.
echo  Compiling ...
javac -encoding UTF-8 -cp "%LIB%\*" -d "%OUT%" @"%SOURCES%"
if errorlevel 1 (
    echo  [ERROR] Compilation failed.
    del "%SOURCES%" & pause & exit /b 1
)
del "%SOURCES%"
echo  [OK] Compilation successful.

:: ── 6. Create photos directory ───────────────────────────────
if not exist "%PROJECT_ROOT%photos\candidates" mkdir "%PROJECT_ROOT%photos\candidates"
echo  [OK] Photos directory ready.

:: ── 7. Package JAR ───────────────────────────────────────────
echo.
echo  Packaging %JAR_NAME% ...

:: Build classpath for manifest from all JARs in lib\
set CP=
for %%f in ("%LIB%\*.jar") do set CP=!CP! lib/%%~nxf
setlocal enabledelayedexpansion

(
    echo Manifest-Version: 1.0
    echo Main-Class: %MAIN_CLASS%
) > "%PROJECT_ROOT%MANIFEST.MF"

jar cfm "%PROJECT_ROOT%%JAR_NAME%" "%PROJECT_ROOT%MANIFEST.MF" -C "%OUT%" .
del "%PROJECT_ROOT%MANIFEST.MF"

if errorlevel 1 (
    echo  [ERROR] JAR packaging failed.
    pause & exit /b 1
)
echo  [OK] %JAR_NAME% created.

echo.
echo  ================================================
echo   Build complete!
echo   Run:  java -cp "%JAR_NAME%;lib\*"  %MAIN_CLASS%
echo   Or double-click run.bat
echo  ================================================
echo.
pause
endlocal
goto :eof

:: ── Helper: check for a jar pattern ─────────────────────────
:checkjar
set found=0
for %%f in ("%LIB%\%~1") do set found=1
if "%found%"=="1" (
    echo  [OK]      %~1
) else (
    echo  [MISSING] %~1  ^<-- Download: %~2
    set MISSING=1
)
goto :eof
