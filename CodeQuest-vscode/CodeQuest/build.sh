#!/bin/sh
set -e
cd "$(dirname "$0")"
rm -rf out && mkdir out
javac -encoding UTF-8 --release 11 -d out $(find src -name "*.java")
cp -r res/lezioni out/
jar --create --file CodeQuest.jar --main-class codequest.Main -C out .
echo "Creato CodeQuest.jar - avvio con: java -jar CodeQuest.jar"
