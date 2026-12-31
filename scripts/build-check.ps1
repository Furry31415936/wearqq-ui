# 本地构建检查：:ui 单元测试 + demo Debug/Release 构建。
# 用法：pwsh -File scripts/build-check.ps1
$ErrorActionPreference = 'Stop'
Set-Location (Split-Path $PSScriptRoot -Parent)

if (Test-Path '.\gradlew.bat') {
  $gradle = '.\gradlew.bat'
} elseif (Test-Path '.\gradlew') {
  $gradle = '.\gradlew'
} else {
  $gradle = 'gradle'
}

& $gradle --no-daemon :ui:testDebugUnitTest :demo:assembleDebug :demo:assembleRelease
if ($LASTEXITCODE -ne 0) {
  throw "build-check failed (exit $LASTEXITCODE)"
}
Write-Host 'build-check OK'
