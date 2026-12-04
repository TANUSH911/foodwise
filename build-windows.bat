@echo off
rem Builds FoodWise as a Windows app: dist\FoodWise\FoodWise.exe, with Java bundled (runs offline, no install).
rem Needs JDK 21 on this PC (JAVA_HOME set, or java on PATH). Run it from the project folder.
setlocal
cd /d "%~dp0"
if defined JAVA_HOME (set "JPACKAGE=%JAVA_HOME%\bin\jpackage.exe") else (set "JPACKAGE=jpackage")

echo [1/2] Building target\foodwise.jar ...
call mvnw.cmd -q -DskipTests package || goto :fail

echo [2/2] Packaging dist\FoodWise ...
if exist target\package rmdir /s /q target\package
if exist dist\FoodWise rmdir /s /q dist\FoodWise
mkdir target\package
copy /y target\foodwise.jar target\package\ >nul || goto :fail
"%JPACKAGE%" --type app-image --input target\package --main-jar foodwise.jar ^
  --name FoodWise --app-version 1.0 --vendor FoodWise --dest dist ^
  --java-options "-Dspring.profiles.active=mysql" || goto :fail
echo.
echo Done. Start it with dist\FoodWise\FoodWise.exe
echo To use another PC, copy the whole dist\FoodWise folder; it needs no Java install.
exit /b 0

:fail
echo Build failed. Check that JDK 21 is installed and JAVA_HOME points to it.
exit /b 1
