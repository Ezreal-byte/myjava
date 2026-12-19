#!/usr/bin/env bash
set -euo pipefail

# One-stop Linux .deb / AppImage packager for MyJava (requires JDK 25 with jlink + jpackage)
APP_NAME="MyJavaStudio"
VERSION="0.1.0"
MAIN_CLASS="io.myjava.demo.ShowcaseApp"

mvn -q package -DskipTests
mvn -q -pl myjava-cli exec:java -Dexec.args="build"

if command -v jlink >/dev/null 2>&1 && command -v jpackage >/dev/null 2>&1; then
  rm -rf dist/linux-runtime dist/linux-out
  jlink --add-modules java.base --strip-debug --no-man-pages --no-header-files --compress=zip-6 --output dist/linux-runtime
  jpackage \
    --type deb \
    --name "$APP_NAME" \
    --app-version "$VERSION" \
    --input dist/MyJavaStudio/app \
    --main-jar MyJavaStudio.jar \
    --main-class "$MAIN_CLASS" \
    --runtime-image dist/linux-runtime \
    --java-options "--enable-native-access=ALL-UNNAMED" \
    --java-options "-XX:+UseSerialGC" \
    --java-options "-XX:+UseCompactObjectHeaders" \
    --java-options "-Xms8m" \
    --java-options "-Xmx64m" \
    --dest dist/linux-out
  echo "[MyJava] Built Linux .deb package in dist/linux-out/"
else
  echo "[MyJava] Install a full JDK 25 (with jlink/jpackage) on Linux to emit .deb/.rpm packages."
fi
