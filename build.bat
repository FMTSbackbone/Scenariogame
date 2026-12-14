@echo off
setlocal
if not exist out mkdir out
javac -encoding UTF-8 -d out src\quest\*.java
if errorlevel 1 exit /b 1
jar cfe quest.jar quest.Main -C out .
echo Build complete: quest.jar
