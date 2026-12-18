#!/usr/bin/env bash
# Builds a signed Android App Bundle: dist/my-little-sword-adventure.aab
# Tools come from GitHub (bundletool, which includes aapt2), Maven Central (Android 14 framework jar
# published by Robolectric, used as android.jar) and apt (dx). No Android Studio or SDK install needed.
#
# Optional env: VERSION_CODE (default 1), VERSION_NAME (default 1.0),
#               KEYSTORE / KEY_ALIAS / KS_PASS to sign with your own upload key.
set -euo pipefail
cd "$(dirname "$0")"
ROOT=$(pwd); A=$ROOT/android; TOOLS=$A/.tools; B=$A/build; OUT=$ROOT/dist
VERSION_CODE=${VERSION_CODE:-1}; VERSION_NAME=${VERSION_NAME:-1.0}
BT_VER=1.17.2; AA_VER=14-robolectric-10818077
mkdir -p "$TOOLS" "$OUT"; rm -rf "$B"; mkdir -p "$B"

BT=$TOOLS/bundletool-all-$BT_VER.jar; AJ=$TOOLS/android-all-$AA_VER.jar; AAPT2=$TOOLS/aapt2
[ -f "$BT" ] || curl -fL -o "$BT" "https://github.com/google/bundletool/releases/download/$BT_VER/bundletool-all-$BT_VER.jar"
[ -f "$AJ" ] || curl -fL -o "$AJ" "https://repo.maven.apache.org/maven2/org/robolectric/android-all/$AA_VER/android-all-$AA_VER.jar"
[ -x "$AAPT2" ] || { unzip -p "$BT" linux/aapt2 > "$AAPT2"; chmod +x "$AAPT2"; }
command -v dalvik-exchange >/dev/null || apt-get install -y dalvik-exchange

echo "• game assets"
mkdir -p "$B/assets/icons"; cp index.html manifest.webmanifest CREDITS.md "$B/assets/"; cp icons/*.png "$B/assets/icons/"; cp -r music lib "$B/assets/"

echo "• resources + manifest"
"$AAPT2" compile --dir "$A/res" -o "$B/res.zip"
"$AAPT2" link --proto-format -o "$B/base.apk" -I "$AJ" --manifest "$A/AndroidManifest.xml" \
  --min-sdk-version 24 --target-sdk-version 36 --version-code "$VERSION_CODE" --version-name "$VERSION_NAME" \
  -A "$B/assets" --auto-add-overlay "$B/res.zip"

echo "• code"
javac --release 8 -nowarn -Xlint:-options -classpath "$AJ" -d "$B/classes" $(find "$A/src" -name '*.java')
dalvik-exchange --dex --min-sdk-version=24 --output="$B/classes.dex" "$B/classes"

echo "• bundle"
mkdir -p "$B/module/manifest" "$B/module/dex"
(cd "$B/module" && unzip -q ../base.apk && mv AndroidManifest.xml manifest/ && cp ../classes.dex dex/ && zip -qr ../base.zip .)
AAB=$OUT/my-little-sword-adventure.aab; rm -f "$AAB"
java -jar "$BT" build-bundle --modules="$B/base.zip" --output="$AAB"

echo "• signing"
KS=${KEYSTORE:-$A/upload-keystore.jks}; ALIAS=${KEY_ALIAS:-upload}; INFO=$A/upload-keystore-info.txt
if [ ! -f "$KS" ]; then
  KS_PASS=${KS_PASS:-$(head -c 32 /dev/urandom | base64 | tr -dc 'A-Za-z0-9' | head -c 20)}
  keytool -genkeypair -keystore "$KS" -alias "$ALIAS" -keyalg RSA -keysize 2048 -validity 10000 \
    -storepass "$KS_PASS" -keypass "$KS_PASS" -dname "CN=My Little Sword Adventure" >/dev/null 2>&1
  printf 'Upload keystore for My Little Sword Adventure\nfile: upload-keystore.jks\nalias: %s\npassword: %s\n\nKEEP THIS FILE AND PASSWORD SAFE AND PRIVATE. Google Play needs the same upload key for every update.\n' "$ALIAS" "$KS_PASS" > "$INFO"
fi
KS_PASS=${KS_PASS:-$(sed -n 's/^password: //p' "$INFO")}
jarsigner -keystore "$KS" -storepass "$KS_PASS" -sigalg SHA256withRSA -digestalg SHA-256 "$AAB" "$ALIAS" >/dev/null
java -jar "$BT" validate --bundle="$AAB" >/dev/null
echo "Built $AAB ($(du -h "$AAB" | cut -f1)), versionCode $VERSION_CODE, signed with $(basename "$KS")"

echo "• test APK (install directly on a phone to try it)"
APKS=$B/app.apks; rm -f "$APKS"
java -jar "$BT" build-apks --bundle="$AAB" --output="$APKS" --mode=universal --ks="$KS" --ks-key-alias="$ALIAS" --ks-pass="pass:$KS_PASS" >/dev/null
unzip -p "$APKS" universal.apk > "$OUT/my-little-sword-adventure.apk"
echo "Built $OUT/my-little-sword-adventure.apk ($(du -h "$OUT/my-little-sword-adventure.apk" | cut -f1))"
