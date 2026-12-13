// MainActivity.kt — mevcut onResume() içine eklenir.

if (::androidApi.isInitialized) {
    androidApi.onResumeApkInstall()
}
