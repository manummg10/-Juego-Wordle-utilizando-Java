@echo off
rem Lanza el Wordle con la consola en UTF-8 para que se vean bien la Ñ y las tildes.
chcp 65001 >nul
java -Dfile.encoding=UTF-8 -jar "%~dp0WordleManu.jar" %*
pause
