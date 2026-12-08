#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
PACKAGE="com.minimal.launcher"

usage() {
  echo "Usage: tools/uninstall.sh [--app] [--toolchain] [--all]"
  echo "  --app        remove Minimal Launcher from the connected phone"
  echo "  --toolchain  delete the folder-local JDK, Android SDK, Gradle and build output"
  echo "  --all        both"
}

remove_app() {
  local adb="$ROOT/.toolchain/android-sdk/platform-tools/adb"
  [ -x "$adb" ] || adb="$(command -v adb || true)"
  if [ -z "$adb" ]; then
    echo "adb not found; uninstall the app from the phone's settings instead."
    return
  fi
  "$adb" uninstall "$PACKAGE" && echo "Removed $PACKAGE from the phone."
}

remove_toolchain() {
  [ -x "$ROOT/.toolchain/android-sdk/platform-tools/adb" ] && "$ROOT/.toolchain/android-sdk/platform-tools/adb" kill-server || true
  rm -rf "$ROOT/.toolchain" "$ROOT/.gradle" "$ROOT/build" "$ROOT/app/build" "$ROOT/local.properties" "$ROOT/.kotlin"
  echo "Removed folder-local toolchain and build output."
}

case "${1:-}" in
  --app) remove_app ;;
  --toolchain) remove_toolchain ;;
  --all) remove_app; remove_toolchain ;;
  *) usage; exit 1 ;;
esac
