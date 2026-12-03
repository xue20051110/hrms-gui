@echo off
rem Builds the project if needed and starts the desktop application.
cd /d "%~dp0"
if not exist "target\hrms-gui.jar" (
    echo Building the application...
    call mvn -q clean package
    if errorlevel 1 exit /b 1
)
java -jar "target\hrms-gui.jar"