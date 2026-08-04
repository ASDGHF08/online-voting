@echo off
:: ============================================================
::  Online Voting Management System — Windows Run Script
::  Run AFTER build.bat has been executed successfully.
:: ============================================================

setlocal

set PROJECT_ROOT=%~dp0
set JAR_NAME=VotingSystem.jar
set LIB=%PROJECT_ROOT%lib
set MAIN_CLASS=votingsystem.Main

if not exist "%PROJECT_ROOT%%JAR_NAME%" (
    echo  [ERROR] %JAR_NAME% not found. Please run build.bat first.
    pause
    exit /b 1
)

for %%f in ("%LIB%\*.jar") do set CONNECTOR_JAR=%%~nxf

java -cp "%PROJECT_ROOT%%JAR_NAME%;%LIB%\%CONNECTOR_JAR%" %MAIN_CLASS%

endlocal
