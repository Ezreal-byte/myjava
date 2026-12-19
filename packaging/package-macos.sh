#!/usr/bin/env bash
set -euo pipefail

# One-stop macOS .app + .dmg packager for MyJava (requires JDK 25 with jlink + jpackage)
APP_NAME="MyJavaStudio"
VERSION="0.1.0"
MAIN_CLASS="io.myjava.demo.ShowcaseApp"

mvn -q package -DskipTests
mvn -q -pl myjava-cli exec:java -Dexec.args="build"

if command -v jlink >/dev/null 2>&1 && command -v jpackage >/dev/null 2>&1; then
  rm -rf dist/macos-runtime dist/macos-out
  jlink --add-modules java.base --strip-debug --no-man-pages --no-header-files --compress=zip-6 --output dist/macos-runtime
  jpackage \
    --type dmg \
    --name "$APP_NAME" \
    --app-version "$VERSION" \
    --input dist/MyJavaStudio/app \
    --main-jar MyJavaStudio.jar \
    --main-class "$MAIN_CLASS" \
    --runtime-image dist/macos-runtime \
    --java-options "--enable-native-access=ALL-UNNAMED" \
    --java-options "-XX:+UseSerialGC" \
    --java-options "-XX:+UseCompactObjectHeaders" \
    --java-options "-Xms8m" \
    --java-options "-Xmx64m" \
    --dest dist/macos-out
  echo "[MyJava] Built macOS DMG in dist/macos-out/"
else
  echo "[MyJava] Install a full JDK 25 (with jlink/jpackage) on macOS to emit signed .app/.dmg bundles."
fi
