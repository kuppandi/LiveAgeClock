#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "$0")" && pwd)"
PKG_DIR="$ROOT_DIR"

LABEL="com.birthon.ageliveclockmac"
LAUNCH_AGENTS_DIR="$HOME/Library/LaunchAgents"
PLIST_PATH="$LAUNCH_AGENTS_DIR/$LABEL.plist"
LOG_DIR="$HOME/Library/Logs/AgeLiveClockMac"
OUT_LOG="$LOG_DIR/out.log"
ERR_LOG="$LOG_DIR/err.log"

echo "Building AgeLiveClockMac (release)…"
mkdir -p "$LOG_DIR"

pushd "$PKG_DIR" >/dev/null
swift build -c release
popd >/dev/null

BIN_PATH="$PKG_DIR/.build/release/AgeLiveClockMac"
if [[ ! -x "$BIN_PATH" ]]; then
  echo "Expected binary not found at: $BIN_PATH" >&2
  exit 1
fi

mkdir -p "$LAUNCH_AGENTS_DIR"

cat > "$PLIST_PATH" <<EOF
<?xml version="1.0" encoding="UTF-8"?>
<!DOCTYPE plist PUBLIC "-//Apple//DTD PLIST 1.0//EN" "http://www.apple.com/DTDs/PropertyList-1.0.dtd">
<plist version="1.0">
<dict>
  <key>Label</key>
  <string>$LABEL</string>

  <key>ProgramArguments</key>
  <array>
    <string>$BIN_PATH</string>
  </array>

  <key>RunAtLoad</key>
  <true/>

  <key>KeepAlive</key>
  <true/>

  <key>StandardOutPath</key>
  <string>$OUT_LOG</string>
  <key>StandardErrorPath</key>
  <string>$ERR_LOG</string>

  <key>ProcessType</key>
  <string>Interactive</string>
</dict>
</plist>
EOF

echo "Installing LaunchAgent: $PLIST_PATH"

# Reload cleanly (ignore errors if not loaded yet)
launchctl bootout "gui/$(id -u)" "$PLIST_PATH" >/dev/null 2>&1 || true
launchctl bootstrap "gui/$(id -u)" "$PLIST_PATH"
launchctl enable "gui/$(id -u)/$LABEL" || true

echo "Done."
echo "It will start now and at every login."
echo "To uninstall: launchctl bootout gui/$(id -u) \"$PLIST_PATH\" && rm -f \"$PLIST_PATH\""

