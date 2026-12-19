#!/data/data/com.termux/files/usr/bin/bash
# One-time setup: JDK 17 + Gradle 8.9 + Android SDK (platform 34) + aarch64 aapt2 for Termux
set -e
pkg update -y
pkg install -y openjdk-17 aapt2 wget unzip git

export JAVA_HOME="${JAVA_HOME:-$PREFIX/lib/jvm/java-17-openjdk}"
export ANDROID_HOME="$HOME/android-sdk"

# ---- Gradle 8.9 (pure Java, works on aarch64) ----
if [ ! -d "$HOME/gradle-8.9" ]; then
  cd "$HOME"
  wget -O gradle.zip https://services.gradle.org/distributions/gradle-8.9-bin.zip
  unzip -q gradle.zip && rm gradle.zip
fi

# ---- Android command-line tools + SDK packages ----
mkdir -p "$ANDROID_HOME/cmdline-tools"
if [ ! -d "$ANDROID_HOME/cmdline-tools/latest" ]; then
  cd "$ANDROID_HOME/cmdline-tools"
  wget -O cmdtools.zip https://dl.google.com/android/repository/commandlinetools-linux-11076708_latest.zip
  unzip -q cmdtools.zip && mv cmdline-tools latest && rm cmdtools.zip
fi
yes | "$ANDROID_HOME/cmdline-tools/latest/bin/sdkmanager" --licenses >/dev/null || true
"$ANDROID_HOME/cmdline-tools/latest/bin/sdkmanager" "platforms;android-34" "build-tools;34.0.0"

echo ""
echo "Setup complete. Ab project folder me ja kar:  bash build.sh"
