#!/bin/sh
set -eu
mkdir -p out
javac -encoding UTF-8 -d out src/quest/*.java
jar cfe quest.jar quest.Main -C out .
echo "Build complete: quest.jar"
