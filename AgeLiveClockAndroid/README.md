## Age Live Clock (Android) — no Android Studio

This builds and installs the app with **command-line tools only**.

### What you get
- **Ongoing notification** that updates your live age (best “always visible”, can show on lock screen if enabled)
- **Home screen widget** (periodic updates; Android limits update frequency)

### 1) Install prerequisites (macOS)
Install Homebrew if you don't have it, then:

```bash
brew install --cask temurin@17
brew install android-platform-tools
brew install --cask android-commandlinetools
brew install gradle
```

Make sure Java 17 is active:

```bash
java -version
```

### 2) Set up Android SDK (command line)
The `android-commandlinetools` package installs `sdkmanager`. You need an SDK root, for example:

```bash
export ANDROID_SDK_ROOT="$HOME/Library/Android/sdk"
mkdir -p "$ANDROID_SDK_ROOT"
```

Then install required SDK pieces:

```bash
sdkmanager --sdk_root="$ANDROID_SDK_ROOT" --licenses
sdkmanager --sdk_root="$ANDROID_SDK_ROOT" \
  "platform-tools" \
  "platforms;android-36" \
  "build-tools;36.0.0"
```

### 3) Build + install to your phone (USB)
Enable **Developer options → USB debugging** on your phone, plug it in, then:

```bash
adb devices
```

Build (first time is slower):

```bash
cd AgeLiveClockAndroid
gradle :app:assembleDebug
```

Install the APK:

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

### 4) Make it show on lock screen
On your phone:
- Settings → Notifications → **Age Live Clock** → enable **Lock screen notifications**
- (Optional) disable battery optimization for the app if your phone kills the service

### Notes
- The ongoing notification is powered by a **foreground service**, so it can keep updating.
- Battery usage mainly depends on **Hz** (update rate). Default is **1 Hz**.

