#!/usr/bin/env bash
set -euo pipefail

adb root
adb wait-for-device
sleep 5
adb shell input keyevent 82

./gradlew :uhabits-android:connectedDebugAndroidTest --no-daemon
