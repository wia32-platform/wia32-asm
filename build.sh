#!/usr/bin/env bash
# Usage: ./build.sh [test]    Requires JDK 17+ and curl.
set -euo pipefail
cd "$(dirname "$0")"

MAVEN=https://repo1.maven.org/maven2
ANTLR=lib/antlr-4.13.2-complete.jar
ANTLR_SHA256=eae2dfa119a64327444672aff63e9ec35a20180dc5b8090b7a6ab85125df4d76
JUNIT=lib/junit-platform-console-standalone-1.10.2.jar

fetch() {
    [ -f "$1" ] && return
    mkdir -p lib
    echo "Downloading $1"
    curl -fsSL -o "$1.part" "$2"
    mv "$1.part" "$1"
}

sha() {
    if command -v "sha${1}sum" >/dev/null; then "sha${1}sum" "$2"; else shasum -a "$1" "$2"; fi | cut -d' ' -f1
}

fetch "$ANTLR" "$MAVEN/org/antlr/antlr4/4.13.2/antlr4-4.13.2-complete.jar"
[ "$(sha 256 "$ANTLR")" = "$ANTLR_SHA256" ] || { echo "Checksum mismatch: $ANTLR" >&2; exit 1; }

rm -rf build dist
GRAMMARS=src/main/java/ASM_3osheet/ANTRL
generate() {
    local out="$PWD/build/generated/ASM_3osheet/ANTRL/$1"
    mkdir -p "$out"
    (cd "$GRAMMARS/$1" && java -cp "$OLDPWD/$ANTLR" org.antlr.v4.Tool -visitor \
        -package "ASM_3osheet.ANTRL.$1" -lib "$out" -o "$out" "$2.g4")
}
generate Instruction Literals
generate Instruction ASM
generate PathVariable PathVariable

mkdir -p build/classes dist
javac -encoding utf-8 --release 17 -cp "$ANTLR" -d build/classes $(find src/main/java build/generated -name '*.java')

echo "Class-Path: ../$ANTLR" > build/manifest.txt
jar --create --file dist/asm-compiler.jar --main-class ASM_3osheet.App --manifest build/manifest.txt -C build/classes .
echo "Built dist/asm-compiler.jar"

if [ "${1:-}" = test ]; then
    URL="$MAVEN/org/junit/platform/junit-platform-console-standalone/1.10.2/junit-platform-console-standalone-1.10.2.jar"
    fetch "$JUNIT" "$URL"
    [ "$(sha 1 "$JUNIT")" = "$(curl -fsSL "$URL.sha1")" ] || { echo "Checksum mismatch: $JUNIT" >&2; exit 1; }
    mkdir -p build/test-classes
    javac -encoding utf-8 --release 17 -cp "build/classes:$ANTLR:$JUNIT" -d build/test-classes src/test/java/*.java
    java -jar "$JUNIT" execute -cp "build/classes:$ANTLR:build/test-classes" --scan-classpath build/test-classes
fi
