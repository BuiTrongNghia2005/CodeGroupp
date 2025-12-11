@echo off
echo ========================================
echo   Starting Backend Server
echo ========================================
echo.

cd /d "%~dp0"
echo Current directory: %CD%
echo.

if not exist "package.json" (
    echo ERROR: package.json not found!
    echo Please make sure you are in the backend directory.
    pause
    exit /b 1
)

if not exist "node_modules" (
    echo ERROR: node_modules not found!
    echo Please run "install.bat" first.
    pause
    exit /b 1
)

echo Starting server...
echo.
echo Press Ctrl+C to stop the server
echo.

npm start

pause

