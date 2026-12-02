#!/bin/bash
# Wishi Files build: aapt + javac + dx + zipalign + apksigner (no Gradle needed; see README)
set -e
cd "$(dirname "$0")"
AJ=/usr/lib/android-sdk/platforms/android-23/android.jar
# Version and signing come from the environment so CI can set them; the defaults build a local debug-style release.
VERSION_NAME=${VERSION_NAME:-$(cat VERSION)}; VERSION_CODE=${VERSION_CODE:-8}
KEYSTORE=${KEYSTORE:-tools/release.keystore}; KS_PASS=${KS_PASS:-wishi123}; KEY_ALIAS=${KEY_ALIAS:-wishi}; KEY_PASS=${KEY_PASS:-$KS_PASS}
export KS_PASS KEY_PASS
B=build; rm -rf $B; mkdir -p $B/gen $B/classes
aapt package -f -M AndroidManifest.xml -S res -A assets -I $AJ -J $B/gen -F $B/base.apk --min-sdk-version 23 --target-sdk-version 34 --version-code "$VERSION_CODE" --version-name "$VERSION_NAME"
javac -source 8 -target 8 -Xlint:-options -encoding UTF-8 -bootclasspath $AJ -d $B/classes $(find $B/gen -name R.java) src/org/wishy/files/*.java
dalvik-exchange --dex --min-sdk-version=23 --output=$B/classes.dex $B/classes
python3 tools/patch_manifest.py $B/base.apk $B/classes.dex $B/unsigned.apk
zipalign -f -p 4 $B/unsigned.apk $B/aligned.apk
[ -f "$KEYSTORE" ] || keytool -genkeypair -keystore "$KEYSTORE" -storepass "$KS_PASS" -keypass "$KEY_PASS" -alias "$KEY_ALIAS" -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=Wishi Files, O=wishissue" >/dev/null 2>&1
apksigner sign --ks "$KEYSTORE" --ks-pass env:KS_PASS --key-pass env:KEY_PASS --ks-key-alias "$KEY_ALIAS" --out $B/WishiFiles.apk $B/aligned.apk
apksigner verify --verbose $B/WishiFiles.apk | head -6
ls -l $B/WishiFiles.apk | awk '{print "APK bytes:",$5}'
