#!/bin/bash
# 부처님 말씀 위젯 APK (Android SDK·Gradle 없이 빌드)
# 도구(TOOLS, 기본 /home/user/tools, Maven Central): android.jar = com.google.android:android:4.1.1.4,
#   dx.jar = com.jakewharton.android.repackaged:dalvik-dx:16.0.1, apksig.jar = com.android.tools.build:apksig:2.3.0
# 서명 키: keys/key.p12 (별칭 maeum, 비밀번호 keys/KEY_PASS.txt). 업데이트는 같은 키로 서명해야 한다. 키는 절대 공개하지 않는다.
# 사용: bash build.sh ko  또는  bash build.sh en  (영문판은 패키지 net.maeum.buddha.en, 두 앱을 함께 설치할 수 있다)
# 새 버전: axml.py의 VERSION_CODE를 올린다. 말씀은 ../data/quotes.tsv를 고친다(순서를 바꾸면 그날의 말씀 순서가 바뀐다).
set -e; cd "$(dirname "$0")"
T=${TOOLS:-/home/user/tools}
LANG_CODE=${1:-ko}   # ko | en
rm -rf gen-src assets && python3 make_assets.py $LANG_CODE
[ -f res/mipmap/ic_launcher.png ] || python3 make_icon.py
if [ ! -f keys/key.p12 ]; then
  mkdir -p keys; python3 -c "import secrets;print(secrets.token_urlsafe(18))" > keys/KEY_PASS.txt
  keytool -genkeypair -alias maeum -keyalg RSA -keysize 2048 -validity 10000 -storetype PKCS12 \
    -keystore keys/key.p12 -storepass "$(cat keys/KEY_PASS.txt)" -dname "CN=Maeum Buddha Widget" 2>/dev/null
fi
rm -rf classes gen && mkdir classes gen
javac --release 8 -nowarn -cp $T/android.jar -d classes $(find src gen-src -name '*.java') 2>&1 | grep -v JAVA_TOOL || true
java -cp $T/dx.jar com.android.dx.command.Main --dex --min-sdk-version=24 --output=classes.dex classes 2>&1 | grep -v JAVA_TOOL || true
python3 axml.py gen $LANG_CODE >/dev/null
python3 - <<'PY'
import zipfile, os
files = [('AndroidManifest.xml', 'gen/AndroidManifest.xml', False), ('resources.arsc', 'gen/resources.arsc', True),
         ('classes.dex', 'classes.dex', False), ('res/mipmap/ic_launcher.png', 'res/mipmap/ic_launcher.png', True),
         ('res/layout/widget.xml', 'gen/res/layout/widget.xml', False), ('res/xml/widget_info.xml', 'gen/res/xml/widget_info.xml', False),
         ('res/drawable/widget_bg.xml', 'gen/res/drawable/widget_bg.xml', False), ('res/drawable/btn_bg.xml', 'gen/res/drawable/btn_bg.xml', False),
         ('assets/index.html', 'assets/index.html', False), ('assets/quotes.tsv', 'assets/quotes.tsv', False),
         ('assets/ic_notify.png', 'assets/ic_notify.png', True)]
with open('unsigned.apk', 'wb') as fp:
    z = zipfile.ZipFile(fp, 'w')
    for name, path, stored in files:
        zi = zipfile.ZipInfo(name, date_time=(2026, 12, 16, 0, 0, 0)); zi.create_system = 0
        if stored:
            zi.compress_type = zipfile.ZIP_STORED; off = fp.tell() + 30 + len(name.encode()); zi.extra = b'\0' * ((4 - off % 4) % 4)
        else: zi.compress_type = zipfile.ZIP_DEFLATED
        z.writestr(zi, open(path, 'rb').read())
    z.close()
print('packed')
PY
javac -nowarn -cp $T/apksig.jar -d . Sign.java 2>&1 | grep -v JAVA_TOOL || true
J="--add-exports java.base/sun.security.x509=ALL-UNNAMED --add-exports java.base/sun.security.pkcs=ALL-UNNAMED --add-exports java.base/sun.security.util=ALL-UNNAMED"
OUT=../dist/buddha-widget-$LANG_CODE.apk; mkdir -p ../dist; rm -f $OUT
java $J -cp $T/apksig.jar:. Sign sign keys/key.p12 "$(cat keys/KEY_PASS.txt)" unsigned.apk $OUT 2>&1 | grep -v JAVA_TOOL
java $J -cp $T/apksig.jar:. Sign verify $OUT 2>&1 | grep -v JAVA_TOOL
rm -rf classes unsigned.apk *.class gen-src
ls -la $OUT
