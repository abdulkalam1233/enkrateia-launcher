#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
TOOLCHAIN="$ROOT/.toolchain"
GRADLE_VERSION="9.4.1"
CMDLINE_TOOLS_URL="https://dl.google.com/android/repository/commandlinetools-linux-13114758_latest.zip"
JDK_URL="https://api.adoptium.net/v3/binary/latest/21/ga/linux/x64/jdk/hotspot/normal/eclipse"
GRADLE_URL="https://services.gradle.org/distributions/gradle-${GRADLE_VERSION}-bin.zip"
SDK_PACKAGES=("platform-tools" "platforms;android-37.0" "build-tools;37.0.0" "build-tools;36.0.0")

mkdir -p "$TOOLCHAIN/downloads"
cd "$TOOLCHAIN"

if [ ! -x jdk/bin/java ]; then
  echo "Downloading JDK 21..."
  curl -fL --progress-bar -o downloads/jdk.tar.gz "$JDK_URL"
  mkdir -p jdk && tar -xzf downloads/jdk.tar.gz -C jdk --strip-components=1
fi
export JAVA_HOME="$TOOLCHAIN/jdk"

if [ ! -x android-sdk/cmdline-tools/latest/bin/sdkmanager ]; then
  echo "Downloading Android command-line tools..."
  curl -fL --progress-bar -o downloads/cmdline-tools.zip "$CMDLINE_TOOLS_URL"
  rm -rf android-sdk/cmdline-tools/latest downloads/cmdline-tools
  unzip -q downloads/cmdline-tools.zip -d downloads
  mkdir -p android-sdk/cmdline-tools
  mv downloads/cmdline-tools android-sdk/cmdline-tools/latest
fi
export ANDROID_HOME="$TOOLCHAIN/android-sdk"
export GRADLE_USER_HOME="$TOOLCHAIN/gradle-home"

echo "Installing Android SDK packages..."
{ yes || true; } | "$ANDROID_HOME/cmdline-tools/latest/bin/sdkmanager" --sdk_root="$ANDROID_HOME" --licenses > /dev/null
"$ANDROID_HOME/cmdline-tools/latest/bin/sdkmanager" --sdk_root="$ANDROID_HOME" "${SDK_PACKAGES[@]}"

if [ ! -x "$ROOT/gradlew" ]; then
  if [ ! -x "gradle-${GRADLE_VERSION}/bin/gradle" ]; then
    echo "Downloading Gradle ${GRADLE_VERSION}..."
    curl -fL --progress-bar -o downloads/gradle.zip "$GRADLE_URL"
    unzip -q downloads/gradle.zip
  fi
  (cd "$ROOT" && "$TOOLCHAIN/gradle-${GRADLE_VERSION}/bin/gradle" wrapper --gradle-version "$GRADLE_VERSION")
fi

echo "sdk.dir=$ANDROID_HOME" > "$ROOT/local.properties"
rm -rf downloads
echo "Done. Run: source tools/env.sh && ./gradlew installDebug"
