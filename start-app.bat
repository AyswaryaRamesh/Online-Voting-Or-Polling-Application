@echo off
echo ========================================
echo  Online Voting/Polling Application
echo ========================================
echo.
echo This will start both the backend and frontend servers.
echo Backend will run on: http://localhost:8080
echo Frontend will run on: http://localhost:8081
echo.
echo Press any key to continue or Ctrl+C to cancel...
pause >nul

echo.
echo Starting Backend Server...
start "Backend Server" cmd /k "cd springapp && mvnw.cmd spring-boot:run"

echo Waiting for backend to initialize...
timeout /t 10 /nobreak >nul

echo.
echo Starting Frontend Server...
start "Frontend Server" cmd /k "cd reactapp && npm start"

echo.
echo ========================================
echo  Servers are starting up!
echo ========================================
echo Backend: http://localhost:8080
echo Frontend: http://localhost:8081
echo H2 Console: http://localhost:8080/h2-console
echo.
echo Default login credentials:
echo Username: admin, Password: admin123 (Admin)
echo Username: user, Password: user123 (User)
echo.
echo Press any key to exit this window...
pause >nul