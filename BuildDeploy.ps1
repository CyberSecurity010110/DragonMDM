$ErrorActionPreference = "Stop"

Write-Host "Building DragonMDM (assembleDebug)..."
./gradlew assembleDebug

$apkPath = "app/build/outputs/apk/debug/app-debug.apk"

if (Test-Path $apkPath) {
    Write-Host "APK Built successfully: $apkPath"
    
    Write-Host "Installing APK via ADB..."
    adb install -r $apkPath
    Write-Host "Deployment complete."
} else {
    Write-Error "APK build failed, $apkPath not found."
}
