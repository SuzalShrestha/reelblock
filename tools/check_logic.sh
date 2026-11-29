#!/bin/sh
# Runs the self-check for the streak and milestone logic (tools/logic/.../StateCheck.java) on a plain JVM
# against the classes build.sh already compiled. No Android, no Robolectric, no Maven.
#   ./build.sh && tools/check_logic.sh
set -e
cd "$(dirname "$0")/.."
[ -d out/classes ] || { echo "run ./build.sh first"; exit 1; }
SDK=${ANDROID_HOME:-$HOME/Library/Android/sdk}
JAR=${ANDROID_JAR:-$(ls "$SDK"/platforms/android-*/android.jar | sort -V | tail -1)}
mkdir -p out/logic
javac -nowarn -cp "out/classes:$JAR" -d out/logic tools/logic/dev/local/reelblock/StateCheck.java
java -cp "out/logic:out/classes:$JAR" dev.local.reelblock.StateCheck
