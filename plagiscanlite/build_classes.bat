@echo off
setlocal
set ROOT_DIR=%~dp0
set OUT_DIR=%ROOT_DIR%build\classes

if not exist "%OUT_DIR%" mkdir "%OUT_DIR%"
if not exist "%OUT_DIR%\assets" mkdir "%OUT_DIR%\assets"
if exist "%ROOT_DIR%assets\*" copy /Y "%ROOT_DIR%assets\*" "%OUT_DIR%\assets\" >nul

javac -encoding UTF-8 -d "%OUT_DIR%" "%ROOT_DIR%PlagiScanLite.java" "%ROOT_DIR%MesinKata.java" "%ROOT_DIR%EkstraktorDokumen.java" "%ROOT_DIR%PlagiScanMenu1.java" "%ROOT_DIR%gui\MenuInputGUI.java"
if %ERRORLEVEL% NEQ 0 (
    echo [ERROR] Kompilasi Java gagal! Pastikan JDK terpasang dan javac ada di PATH.
    exit /b %ERRORLEVEL%
)

jar cfe "%ROOT_DIR%build\PlagiScanLite.jar" PlagiScanLite -C "%OUT_DIR%" .
echo [OK] Kompilasi & JAR berhasil dibuat.
endlocal
