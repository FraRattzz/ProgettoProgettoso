@echo off
cd /d "%~dp0"
if exist out rmdir /s /q out
mkdir out
javac -encoding UTF-8 --release 11 -d out src\codequest\Main.java src\codequest\model\*.java src\codequest\ui\*.java || goto :errore
xcopy /e /i /q res\lezioni out\lezioni >nul || goto :errore
jar --create --file CodeQuest.jar --main-class codequest.Main -C out . || goto :errore
echo Creato CodeQuest.jar - avvio con: java -jar CodeQuest.jar
goto :eof
:errore
echo Compilazione fallita.
exit /b 1
