@echo off
echo Stopping any process on port 8080...

for /f "tokens=5" %%a in ('netstat -ano ^| findstr :8080 ^| findstr LISTENING') do (
    echo Killing process %%a
    taskkill /F /PID %%a
)

echo.
echo Starting Sagar Realty Properties...
gradlew.bat bootRun
