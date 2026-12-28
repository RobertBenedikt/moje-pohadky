set -eu
mkdir -p out/app
java -jar "$ECJ" -8 -proc:none -cp "$ANDROID" -d out/app Library.java Titles.java
d8 --min-api 23 --lib "$ANDROID" --output out out/app/cz/pohadky/mujkoutek/*.class
aapt package -f -M AndroidManifest.xml -S res -I "$ANDROID" -F out/base.apk
(cd out && zip -q base.apk classes.dex)
zipalign -f 4 out/base.apk out/aligned.apk
apksigner sign --ks "$KEY" --ks-pass env:PASS --out ../Pohadky.apk out/aligned.apk
apksigner verify --verbose ../Pohadky.apk
