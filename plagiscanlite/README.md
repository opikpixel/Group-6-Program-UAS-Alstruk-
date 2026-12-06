# PlagiScan Lite v1.2.0 — Hand-Drawn Minimalism White (Kelompok 6 • Alstruk UIN SGD)

## Anggota Kelompok 6
1. Fathan Syahqila Hariel — 1257050011
2. Ibham Wiradinata — 1257050013
3. Kusnul Khotimah — 1257050023
4. Lutfi Alhamsyah — 1257050117
5. M. Adnan Syarif Ashidik — 1257050025
6. Marcell Putra Pratama — 1257050118

## Cara Compile & Jalankan di PowerShell

```powershell
mkdir -Force build\classes\assets
Copy-Item assets\* build\classes\assets\ -Force
javac -encoding UTF-8 -d build\classes PlagiScanLite.java MesinKata.java EkstraktorDokumen.java PlagiScanMenu1.java gui\MenuInputGUI.java
jar cfe build\PlagiScanLite.jar PlagiScanLite -C build\classes .
java -jar build\PlagiScanLite.jar
```
