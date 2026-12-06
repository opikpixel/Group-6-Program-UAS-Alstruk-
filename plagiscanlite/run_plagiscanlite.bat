@echo off
setlocal
set ROOT_DIR=%~dp0
set JAR_FILE=%ROOT_DIR%build\PlagiScanLite.jar
set OUT_DIR=%ROOT_DIR%build\classes

if exist "%JAR_FILE%" (
    start "" javaw -jar "%JAR_FILE%"
    exit /b 0
)

if not exist "%OUT_DIR%\PlagiScanLite.class" (
    call "%ROOT_DIR%build_classes.bat"
    if %ERRORLEVEL% NEQ 0 exit /b %ERRORLEVEL%
)

start "" javaw -cp "%OUT_DIR%" PlagiScanLite
endlocal
