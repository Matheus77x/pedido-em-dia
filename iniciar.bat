@echo off
cd /d "%~dp0"
where mvn >nul 2>&1
if errorlevel 1 (
 echo Instale o Maven ou use a extensao Maven for Java no VS Code.
 pause
 exit /b 1
)
mvn spring-boot:run
pause
