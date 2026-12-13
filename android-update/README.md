# Android APK update installer

Bu klasör, Hesaplayıcı uygulamasının GitHub Releases üzerinden indirdiği yeni APK'yı indirdikten sonra Android sistem kurulum ekranını açması için gereken native değişikliği içerir.

## Uygulanan akış
1. Web tarafı güncelleme bulunduğunda AndroidAPI.installApkFromUrl(APK_URL) çağırır.
2. Native bridge yalnızca HTTPS adreslerini kabul eder.
3. APK uygulama cache alanına güvenli şekilde indirilir.
4. Mevcut FileProvider üzerinden content:// URI oluşturulur.
5. Android sistem APK kurulum ekranı ACTION_VIEW ile açılır.
6. Android 8+ cihazlarda bilinmeyen kaynak izni yoksa uygulamanın ilgili ayar ekranı açılır.

## Kaynakta gereken üç değişiklik
- AndroidAPI.kt: android-update/AndroidAPI-installApkFromUrl.patch.kt
- MainActivity.kt: android-update/MainActivity-onResume.patch.kt
- AndroidManifest.xml: android-update/AndroidManifest-install-packages.patch.xml

ZIP içindeki mevcut projede FileProvider ve res/xml/file_paths.xml zaten bulunuyor; bu nedenle ikinci bir provider eklenmemelidir.

Bu GitHub bağlantısında UTF-8 kaynak dosyaları yazılabiliyor; ancak yerel 15 MB ZIP'i doğrudan binary upload olarak GitHub'a aktaracak bir upload/asset endpoint'i bu oturumda bulunmuyor. Bu nedenle burada gerçek patch dosyaları tutuluyor ve ZIP'in tamamı yüklenmiş gibi gösterilmiyor.
