#!/usr/bin/env bash
# Builds the shareable game bundle: dist/my-little-sword-adventure.zip
set -euo pipefail
cd "$(dirname "$0")"
NAME=my-little-sword-adventure
rm -rf "dist/$NAME" "dist/$NAME.zip"
mkdir -p "dist/$NAME/icons"
cp index.html manifest.webmanifest sw.js HOW-TO-PLAY.txt CREDITS.md "dist/$NAME/"; cp -r music lib "dist/$NAME/"
cp icons/*.png "dist/$NAME/icons/"
(cd dist && zip -qr -9 "$NAME.zip" "$NAME")
rm -rf "dist/$NAME"
echo "Built dist/$NAME.zip ($(du -h "dist/$NAME.zip" | cut -f1))"
