#!/bin/sh
set -eu
cd "$(dirname "$0")"
lib=libs/heroes_task_lib-1.0-SNAPSHOT.jar
mkdir -p build/classes-main build/checks dist
javac --release 17 -encoding UTF-8 -cp "$lib" -d build/classes-main src/com/heroes_task/programs/*.java
jar --create --file dist/heroes-task.jar --date=2025-01-01T00:00:00Z -C build/classes-main .
cp="dist/heroes-task.jar:$lib"
javac --release 17 -encoding UTF-8 -cp "$cp" -d build/checks test/*.java
java -ea -cp "build/checks:$cp" BattleTest
