#!/bin/bash
set -euo pipefail
cd "$(dirname "$0")"
: "${ANDROID:?Set ANDROID to the Android 35 android.jar}"
mkdir -p out
dir=$(mktemp -d out/build.XXXXXXXX)
mkdir "$dir/app"
javac -source 8 -target 8 -bootclasspath "$ANDROID:$(dirname "$(command -v d8)")/core-lambda-stubs.jar" -encoding UTF-8 -proc:none -cp "$ANDROID" -d "$dir/app" Library.java Titles.java Night.java Preview.java Covers.java Online.java Hunt.java ParentTimer.java Test.java
java -ea -cp "$dir/app" cz.pohadky.mujkoutek.Test
pkg="$dir/app/cz/pohadky/mujkoutek"
d8 --min-api 23 --lib "$ANDROID" --output "$dir" "$pkg"/{Library*,Night,Preview,Covers,Online*,Hunt,ParentTimer,Titles}.class
aapt package -f -M AndroidManifest.xml -S res -I "$ANDROID" -F "$dir/base.apk"
(cd "$dir" && zip -q base.apk classes.dex)
zipalign -f 4 "$dir/base.apk" out/aligned.apk
if [[ ${1:-} == --unsigned ]]; then exit 0; fi
apksigner sign --ks "$KEY" --ks-pass env:PASS --out out/signed.apk out/aligned.apk
apksigner verify --print-certs out/signed.apk | grep -Fx 'Signer #1 certificate SHA-256 digest: 72861700c62580c8c8727305ab5e37ed39176a2e954ffd887c83c82b3f631b00'
cp out/signed.apk Pohadky.apk
sha256sum Pohadky.apk > SHA256SUMS
