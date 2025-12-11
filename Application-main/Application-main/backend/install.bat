@echo off
echo ========================================
echo   Installing Backend Dependencies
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

echo Found package.json!
echo.
echo Running npm install...
echo.

npm install

if %ERRORLEVEL% EQU 0 (
    echo.
    echo ========================================
    echo   Installation completed successfully!
    echo ========================================
    echo.
    echo Next step: Run "npm start" to start the server
) else (
    echo.
    echo ========================================
    echo   Installation failed!
    echo ========================================
    echo.
    echo Make sure Node.js is installed.
    echo Check: node --version
)

echo.
pause

