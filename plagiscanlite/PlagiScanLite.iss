; Script Inno Setup untuk PlagiScan Lite v1.2.0 (Kelompok 6)

#define MyAppName "PlagiScan Lite"
#define MyAppVersion "1.2.0"
#define MyAppPublisher "Kelompok 6 - Alstruk UIN SGD"

[Setup]
AppId={{8E2D7A4B-6C91-4B2E-9F5A-11C3D4E5F607}
AppName={#MyAppName}
AppVersion={#MyAppVersion}
AppPublisher={#MyAppPublisher}
DefaultDirName={autopf}\{#MyAppName}
DefaultGroupName={#MyAppName}
DisableProgramGroupPage=yes
OutputDir=build\installer
OutputBaseFilename=PlagiScanLite-Setup
SetupIconFile=assets\plagiscanlite.ico
UninstallDisplayIcon={app}\assets\plagiscanlite.ico
Compression=lzma2
SolidCompression=yes
WizardStyle=modern
PrivilegesRequired=lowest

[Files]
Source: "*.java"; DestDir: "{app}"; Flags: ignoreversion
Source: "gui\*.java"; DestDir: "{app}\gui"; Flags: ignoreversion
Source: "assets\*"; DestDir: "{app}\assets"; Flags: ignoreversion recursesubdirs createallsubdirs
Source: "build_classes.bat"; DestDir: "{app}"; Flags: ignoreversion
Source: "run_plagiscanlite.bat"; DestDir: "{app}"; Flags: ignoreversion
Source: "README.md"; DestDir: "{app}"; Flags: ignoreversion
Source: "build\PlagiScanLite.jar"; DestDir: "{app}\build"; Flags: ignoreversion skipifsourcedoesntexist
Source: "build\classes\*"; DestDir: "{app}\build\classes"; Flags: ignoreversion recursesubdirs createallsubdirs skipifsourcedoesntexist

[Icons]
Name: "{group}\{#MyAppName}"; Filename: "javaw.exe"; Parameters: "-jar ""{app}\build\PlagiScanLite.jar"""; WorkingDir: "{app}"; IconFilename: "{app}\assets\plagiscanlite.ico"
Name: "{autodesktop}\{#MyAppName}"; Filename: "javaw.exe"; Parameters: "-jar ""{app}\build\PlagiScanLite.jar"""; WorkingDir: "{app}"; IconFilename: "{app}\assets\plagiscanlite.ico"; Tasks: desktopicon

[Tasks]
Name: "desktopicon"; Description: "Buat shortcut di Desktop"; GroupDescription: "Shortcut Tambahan:"
