@echo off
echo Baue die Mod... (beim ersten Mal dauert das einige Minuten, Internet noetig)
call gradlew.bat build
if errorlevel 1 (
  echo.
  echo FEHLER beim Bauen. Ist Java 21 oder neuer installiert? Schick mir die Fehlermeldung oben.
  pause
  exit /b 1
)
echo.
echo FERTIG: Die Mod liegt in build\libs\mobkeys-1.0.0.jar
echo (NICHT die Datei mit "-sources" im Namen.)
pause
