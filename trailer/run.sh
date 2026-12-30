#!/bin/bash
# Compile the rig when its sources changed, then play a take: run.sh <scenario> key=value...
set -e
here="$(cd "$(dirname "$0")" && pwd)"
root="$(cd "$here/.." && pwd)"
m2="$HOME/.m2/repository"
junit="$(find "$m2/org/junit" "$m2/org/opentest4j" "$m2/org/apiguardian" "$m2/org/jspecify" -name '*.jar' 2>/dev/null | tr '\n' ':')"
support="$(find "$m2/com/b3dgs/lionengine/lionengine-test-support" -name '*SNAPSHOT.jar' | head -1)"
cp="$root/editor/target/swell-window-editor.jar:$root/desktop/target/swell-window.jar:$root/game/target/test-classes:$support:$junit"
build="$here/build"
if [ ! -d "$build" ] || [ -n "$(find "$here/src" -newer "$build/.stamp" -name '*.java' 2>/dev/null)" ] || [ ! -f "$build/.stamp" ]; then
  mkdir -p "$build"
  javac -nowarn -d "$build" -cp "$cp" $(find "$here/src" -name '*.java') 2>&1 | grep -v '^Picked up' || true
  [ -f "$build/trailer/Shoot.class" ] || { echo "compile failed"; exit 1; }
  touch "$build/.stamp"
fi
cd "$root"
exec java -Djava.awt.headless=true -Xmx2g -cp "$build:$cp" trailer.Shoot "$@" 2> >(grep -v '^Picked up' >&2)
