#!/data/data/com.termux/files/usr/bin/bash
# Build the debug APK inside Termux
set -e
cd "$(dirname "$0")"
export JAVA_HOME="${JAVA_HOME:-$PREFIX/lib/jvm/java-17-openjdk}"
export ANDROID_HOME="$HOME/android-sdk"
export PATH="$HOME/gradle-8.9/bin:$PATH"

echo "sdk.dir=$ANDROID_HOME" > local.properties

# Termux is aarch64: Google's aapt2 from Maven is x86-only, so use Termux's own aapt2.
gradle assembleDebug --no-daemon \
  -Pandroid.aapt2FromMavenOverride="$PREFIX/bin/aapt2" \
  -Dorg.gradle.jvmargs="-Xmx1536m"

APK="app/build/outputs/apk/debug/app-debug.apk"
echo ""
echo "APK ready: $APK"
if [ -d "$HOME/storage/downloads" ]; then
  cp "$APK" "$HOME/storage/downloads/YasminAI.apk"
  echo "Copied to Downloads/YasminAI.apk  -> file manager se tap karke install karo."
else
  echo "Tip: 'termux-setup-storage' chalao, phir: cp $APK ~/storage/downloads/YasminAI.apk"
fi
