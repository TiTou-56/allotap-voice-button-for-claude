#!/usr/bin/env bash
# Builds AlloTap.apk with a JDK (17+), curl, unzip and zip. No Gradle, no Android Studio.
# The Android tools come from Google Maven and Maven Central, and are checked by SHA-256.
#
#   ./build.sh                                          signs with a throwaway local key
#   KEYSTORE=x.p12 KS_ALIAS=allotap KS_PASS=... ./build.sh   signs with your own key
set -euo pipefail
cd "$(dirname "$0")"

[ "$(uname -s)-$(uname -m)" = "Linux-x86_64" ] || { echo "This script only runs on Linux x86_64." >&2; exit 1; }

T=.tools
GOOGLE=https://dl.google.com/dl/android/maven2/com/android/tools
CENTRAL=https://repo.maven.apache.org/maven2
mkdir -p "$T"

get() { # name url sha256
    if ! echo "$3  $T/$1" | sha256sum -c --status 2>/dev/null; then
        echo "Downloading $1"
        curl -fsSL -o "$T/$1" "$2"
        echo "$3  $T/$1" | sha256sum -c --status || { echo "Wrong checksum: $1" >&2; exit 1; }
    fi
}
get aapt2.jar "$GOOGLE/build/aapt2/9.5.3-16666295/aapt2-9.5.3-16666295-linux.jar" fa1014cb1431622d292ef55ba870e75882ea19987bec541698b912f446a2d08f
get r8.jar "$GOOGLE/r8/9.6.3/r8-9.6.3.jar" 1b6a1ae2e088c7821256c71e1e5df7b0d0b1e4ed397bede779bfe116754895ac
get apksig.jar "$GOOGLE/build/apksig/9.5.3/apksig-9.5.3.jar" 7ae2e5980c77d853e3513074ee7c822bbdcdcde1668889d17faa7fe8bc8aa821
get android.jar "$CENTRAL/org/robolectric/android-all/16-robolectric-13921718-2/android-all-16-robolectric-13921718-2.jar" ead18e465e8a4c2b93a59d7d7a68c1830f3cd8f1b6bcdfd96f45d658ba979ce3
unzip -oq "$T/aapt2.jar" aapt2 -d "$T" && chmod +x "$T/aapt2"

JDK="$(dirname "$(dirname "$(readlink -f "$(command -v javac)")")")"
rm -rf out && mkdir -p out/gen out/classes out/dex

"$T/aapt2" compile --dir res -o out/res.zip
"$T/aapt2" link -o out/unsigned.apk -I "$T/android.jar" --manifest AndroidManifest.xml --java out/gen out/res.zip
javac --release 17 -nowarn -Xlint:-options -cp "$T/android.jar" -d out/classes $(find src out/gen -name '*.java')
java -cp "$T/r8.jar" com.android.tools.r8.D8 --release --min-api 29 \
    --lib "$T/android.jar" --lib "$JDK" --output out/dex $(find out/classes -name '*.class')
(cd out/dex && zip -qX ../unsigned.apk classes.dex)

if [ -z "${KEYSTORE:-}" ]; then
    KEYSTORE=local.p12 KS_ALIAS=local
    export KS_PASS=throwaway
    [ -f "$KEYSTORE" ] || keytool -genkeypair -storetype PKCS12 -keystore "$KEYSTORE" -storepass "$KS_PASS" \
        -alias "$KS_ALIAS" -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=Local build"
fi
export KS_PASS
java -cp "$T/apksig.jar" tools/Sign.java "$KEYSTORE" "${KS_ALIAS:-allotap}" out/unsigned.apk out/AlloTap.apk
