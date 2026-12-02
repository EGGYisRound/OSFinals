@echo off
REM Build script (Windows).  build.bat       -> dist\SCAN-Simulator.jar
REM                         build.bat test  -> compiles and runs the SCAN tests
setlocal
cd /d "%~dp0"
if exist out rmdir /s /q out
mkdir out
mkdir dist 2>nul
dir /s /b src\*.java > out\sources.txt
javac -encoding UTF-8 -d out @out\sources.txt || exit /b 1
if /i "%1"=="test" (
  mkdir out\test-classes
  javac -encoding UTF-8 -cp out -d out\test-classes test\scheduler\ScanTests.java || exit /b 1
  java -cp out;out\test-classes scheduler.ScanTests
  exit /b %errorlevel%
)
echo Main-Class: scheduler.App> out\manifest.txt
jar cfm dist\SCAN-Simulator.jar out\manifest.txt -C out scheduler || exit /b 1
echo Built dist\SCAN-Simulator.jar  (run with: java -jar dist\SCAN-Simulator.jar)
