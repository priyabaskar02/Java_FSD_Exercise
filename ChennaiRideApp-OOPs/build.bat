@echo off
rem Compile with Java 17 rules, then run the simulated day and the self-check.
cd /d "%~dp0"
chcp 65001 >nul
if exist out rmdir /s /q out
mkdir out
dir /s /b src\*.java > sources.txt
javac --release 17 -encoding UTF-8 -d out @sources.txt
if errorlevel 1 exit /b 1
del sources.txt
echo === Compiled OK. Running ChennaiRideApp ===
java -Dfile.encoding=UTF-8 -cp out com.ridehailing.app.ChennaiRideApp
echo.
echo === Running SelfCheck ===
java -Dfile.encoding=UTF-8 -cp out com.ridehailing.check.SelfCheck
