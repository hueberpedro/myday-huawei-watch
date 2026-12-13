#!/usr/bin/env bash
# Build manual (sem Gradle) do APK debug do companheiro MyDay.
# Requer JDK 17, Android SDK (android-35, build-tools 35.0.0) e
# kotlinc em ../../tools, ou JAVA_HOME/ANDROID_HOME/KOTLINC_HOME.
# Assina com uma debug.keystore local (fora do repositorio).
# Defina DEBUG_KEYSTORE_PASSWORD no ambiente; nenhuma senha fica no codigo.
set -euo pipefail
: "${DEBUG_KEYSTORE_PASSWORD:?Defina DEBUG_KEYSTORE_PASSWORD no ambiente}"
APP_DIR="$(cd "$(dirname "$0")" && pwd)"
TOOLS="$(cd "$APP_DIR/../../tools" && pwd)"
export JAVA_HOME="${JAVA_HOME:-$TOOLS/jdk}"
export ANDROID_HOME="${ANDROID_HOME:-$TOOLS/android-sdk}"
KOTLINC="${KOTLINC_HOME:-$TOOLS/kotlinc}/bin/kotlinc"
export PATH="$JAVA_HOME/bin:$PATH"
BT="$ANDROID_HOME/build-tools/35.0.0"
ANDROID_JAR="$ANDROID_HOME/platforms/android-35/android.jar"
SRC="$APP_DIR/app/src/main/java/com/hueberpedro/myday/companheiro"
WORK="$APP_DIR/app/build/manual"
OUT="$APP_DIR/app/build/outputs/apk/debug"
mkdir -p "$WORK/classes" "$WORK/dex" "$OUT"

# aapt2 manual exige package no manifest; o Gradle usa o namespace.
sed 's|<manifest |<manifest package="com.hueberpedro.myday.companheiro" |' \
  "$APP_DIR/app/src/main/AndroidManifest.xml" > "$WORK/AndroidManifest.xml"
"$BT/aapt2" compile --dir "$APP_DIR/app/src/main/res" -o "$WORK/res.zip"
"$BT/aapt2" link -o "$WORK/unsigned.apk" -I "$ANDROID_JAR" \
  --manifest "$WORK/AndroidManifest.xml" \
  --min-sdk-version 24 --target-sdk-version 35 \
  --version-code 1 --version-name 1.0 "$WORK/res.zip"

"$KOTLINC" -classpath "$ANDROID_JAR" -jvm-target 1.8 -d "$WORK/classes" \
  "$SRC/Contrato.kt" "$SRC/EnviadorRelogio.kt" "$SRC/EnviadorWearEngine.kt" "$SRC/MainActivity.kt"

STDLIB="$(dirname "$(dirname "$KOTLINC")")/lib/kotlin-stdlib.jar"
"$BT/d8" --release --lib "$ANDROID_JAR" --min-api 24 --output "$WORK/dex" \
  $(find "$WORK/classes" -name '*.class') "$STDLIB"

python3 - "$WORK/unsigned.apk" "$WORK/dex/classes.dex" <<'PY'
import sys, zipfile
with zipfile.ZipFile(sys.argv[1], "a", zipfile.ZIP_DEFLATED) as z:
    z.write(sys.argv[2], "classes.dex")
PY

"$BT/zipalign" -f -p 4 "$WORK/unsigned.apk" "$WORK/aligned.apk"
if [ ! -f "$APP_DIR/debug.keystore" ]; then
  keytool -genkeypair -keystore "$APP_DIR/debug.keystore" -storepass "$DEBUG_KEYSTORE_PASSWORD" \
    -keypass "$DEBUG_KEYSTORE_PASSWORD" -alias androiddebugkey -keyalg RSA -keysize 2048 \
    -validity 10000 -dname "CN=Android Debug,O=Android,C=US" >/dev/null 2>&1
fi
"$BT/apksigner" sign --ks "$APP_DIR/debug.keystore" --ks-key-alias androiddebugkey \
  --ks-pass "pass:$DEBUG_KEYSTORE_PASSWORD" --key-pass "pass:$DEBUG_KEYSTORE_PASSWORD" \
  --out "$OUT/myday-companheiro-debug.apk" "$WORK/aligned.apk"
"$BT/apksigner" verify --verbose "$OUT/myday-companheiro-debug.apk"
echo "APK: $OUT/myday-companheiro-debug.apk"
