#!/usr/bin/env sh
# 本地构建检查：:ui 单元测试 + demo Debug/Release 构建。
# 用法：./scripts/build-check.sh
set -eu
cd "$(dirname "$0")/.."
if [ -x ./gradlew ]; then
  GRADLE=./gradlew
else
  GRADLE=gradle
fi
"$GRADLE" --no-daemon :ui:testDebugUnitTest :demo:assembleDebug :demo:assembleRelease
echo "build-check OK"
