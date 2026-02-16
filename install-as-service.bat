@echo off
REM ================================================
REM  Install Sagar Realty Properties as Windows Service
REM ================================================

echo This will install Sagar Realty Properties as a Windows Service
echo that runs automatically on startup!
echo.
pause

REM Check if running as administrator
net session >nul 2>&1
if %errorLevel% neq 0 (
    echo ERROR: Please run this batch file as Administrator!
    echo Right-click and select "Run as administrator"
    pause
    exit /b 1
)

REM Set paths
set APP_DIR=%~dp0
set JAR_FILE=%APP_DIR%build\libs\SagarRealtyProperties.jar
set SERVICE_NAME=SagarRealtyProperties

echo.
echo Installing Windows Service...
echo Service Name: %SERVICE_NAME%
echo JAR Location: %JAR_FILE%
echo.

REM Create service using sc command
sc create "%SERVICE_NAME%" binPath= "java.exe -jar \"%JAR_FILE%\"" start= auto DisplayName= "Sagar Realty Properties Server"

if %errorLevel% equ 0 (
    echo.
    echo ================================================
    echo  SUCCESS! Service installed successfully!
    echo ================================================
    echo.
    echo Service Name: %SERVICE_NAME%
    echo Display Name: Sagar Realty Properties Server
    echo Start Type: Automatic (starts on boot)
    echo.
    echo To start the service now, run:
    echo   sc start %SERVICE_NAME%
    echo.
    echo To stop the service:
    echo   sc stop %SERVICE_NAME%
    echo.
    echo To uninstall the service:
    echo   sc delete %SERVICE_NAME%
    echo.
    echo ================================================
) else (
    echo.
    echo ERROR: Failed to install service!
    echo Make sure you are running as Administrator.
)

pause
