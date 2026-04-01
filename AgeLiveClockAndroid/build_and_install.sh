#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "$0")" && pwd)"
cd "$ROOT_DIR"

if [[ -z "${ANDROID_SDK_ROOT:-}" ]]; then
  echo "ANDROID_SDK_ROOT is not set. Example:"
  echo "  export ANDROID_SDK_ROOT=\"$HOME/Library/Android/sdk\""
  exit 1
fi

if ! command -v adb >/dev/null 2>&1; then
  echo "adb not found. Install android-platform-tools (Homebrew):"
  echo "  brew install android-platform-tools"
  exit 1
fi

if ! command -v sdkmanager >/dev/null 2>&1; then
  echo "sdkmanager not found. Install android-commandlinetools (Homebrew):"
  echo "  brew install --cask android-commandlinetools"
  exit 1
fi

if ! command -v gradle >/dev/null 2>&1; then
  echo "gradle not found. Install gradle (Homebrew):"
  echo "  brew install gradle"
  exit 1
fi

echo "Ensuring SDK components…"
sdkmanager --sdk_root="$ANDROID_SDK_ROOT" "platform-tools" "platforms;android-36" "build-tools;36.0.0" >/dev/null

echo "Building debug APK…"
gradle :app:assembleDebug

APK="app/build/outputs/apk/debug/app-debug.apk"
if [[ ! -f "$APK" ]]; then
  echo "APK not found at $APK" >&2
  exit 1
fi

echo "Connected devices:"
adb devices

echo "Installing APK…"
adb install -r "$APK"

echo "Done. Open 'Age Live Clock' and set your DOB."

