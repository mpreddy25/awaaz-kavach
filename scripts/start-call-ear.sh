#!/usr/bin/env bash
# Starts the call ear on the demo phone (demo edition, phone plugged in with USB debugging on), so
# Kavach hears the caller's voice. Run again after each phone restart or app update.
# Usage: ADB=/path/to/adb bash scripts/start-call-ear.sh       Stop: bash scripts/start-call-ear.sh stop
set -euo pipefail
export MSYS_NO_PATHCONV=1
ADB="${ADB:-adb}"; PKG=app.awaazkavach.companion; TMP=/data/local/tmp/call_ear_secret
"$ADB" shell "pkill -f '[C]allEarServer' || true"
if [ "${1:-}" = stop ]; then "$ADB" shell "run-as $PKG rm -f files/call_ear_secret"; echo "call ear stopped"; exit 0; fi
SECRET=$("$ADB" shell "head -c 32 /dev/urandom | od -An -tx1 | tr -d ' \n'")
printf %s "$SECRET" | "$ADB" shell "umask 077; cat > $TMP"
printf %s "$SECRET" | "$ADB" shell "run-as $PKG sh -c 'umask 077; cat > files/call_ear_secret'"
APK=$("$ADB" shell pm path $PKG | sed -n 's/^package://p' | tr -d '\r' | head -1)
"$ADB" shell "CLASSPATH=$APK setsid nohup app_process / app.awaazkavach.companion.CallEarServer $TMP > /data/local/tmp/call_ear.log 2>&1 < /dev/null &"
sleep 3
"$ADB" shell cat /data/local/tmp/call_ear.log
