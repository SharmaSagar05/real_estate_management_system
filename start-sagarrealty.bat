@echo off
title Sagar Realty Properties Server
echo ================================================
echo    Starting Sagar Realty Properties Server
echo ================================================
echo.

REM Find your IP address
echo Your Server IP Address:
for /f "tokens=2 delims=:" %%a in ('ipconfig ^| findstr /c:"IPv4 Address"') do (
    echo %%a
)
echo.
echo Access your app at:
echo   - Local:   http://localhost:8080
echo   - Network: http://YOUR_IP:8080
echo.
echo ================================================
echo.

REM Run the JAR file
java -jar build\libs\SagarRealtyProperties.jar

pause
