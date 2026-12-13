# Android APK otomatik kurulum güncellemesi

Bu klasör, Android uygulamasındaki GitHub APK güncellemesinin indirme sonrası Android sistem kurulum ekranını açması için hazırlanan değişikliği içerir.

## Hedef akış

1. HTML tarafı GitHub Releases üzerinden yeni APK'yı bulur.
2. `window.AndroidAPI.installApkFromUrl(APK_URL)` çağrılır.
3. Kotlin APK'yı uygulama cache alanına indirir.
4. `FileProvider` ile `content://` URI oluşturulur.
5. Android sistem paket kurucusu açılır.
6. Android 8+ cihazlarda izin kapalıysa uygulamanın "Bilinmeyen kaynaklardan yükleme" ekranı açılır.
7. Kullanıcı izni verdikten sonra uygulamaya dönünce kurulum ekranı yeniden açılır.

## Değiştirilen Android dosyaları

- `app/src/main/java/com/firmaodemehesaplayici/AndroidAPI.kt`
- `app/src/main/java/com/firmaodemehesaplayici/MainActivity.kt`
- `app/src/main/AndroidManifest.xml`

Mevcut `res/xml/file_paths.xml` zaten FileProvider için uygun cache/files yollarını içeriyor.

## Not

Android normal uygulamaların APK'yı sessizce kurmasına izin vermez. Bu nedenle son adımda Android'in kendi "Yükle" onayı gösterilir.
