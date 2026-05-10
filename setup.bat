@echo off
echo ========================================
echo  Setting up Online Voting Application
echo ========================================
echo.
echo Installing frontend dependencies...
cd reactapp
call npm install
if %errorlevel% neq 0 (
    echo.
    echo ERROR: Failed to install frontend dependencies!
    echo Please make sure Node.js and npm are installed.
    pause
    exit /b 1
)

echo.
echo ========================================
echo  Setup Complete!
echo ========================================
echo.
echo You can now start the application by running:
echo   start-app.bat
echo.
echo Or start servers individually:
echo   start-backend.bat  (Spring Boot backend)
echo   start-frontend.bat (React frontend)
echo.
pause