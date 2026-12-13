// AndroidAPI.kt — mevcut importlara Uri ekleyin:
// import android.net.Uri
//
// AndroidAPI sınıfının içine ekleyin:

private var pendingApkInstallFile: File? = null

@JavascriptInterface
fun installApkFromUrl(url: String) {
    if (!gate.allows("installApkFromUrl")) return

    val source = url.trim()
    if (!source.startsWith("https://", ignoreCase = true)) {
        runOnUiThread {
            Toast.makeText(context, "Güncelleme adresi güvenli değil.", Toast.LENGTH_LONG).show()
        }
        return
    }

    Thread {
        var connection: java.net.HttpURLConnection? = null
        var tempFile: File? = null

        try {
            var currentUrl = source
            var redirects = 0

            while (redirects <= 5) {
                val urlObj = java.net.URL(currentUrl)
                connection = urlObj.openConnection() as java.net.HttpURLConnection
                connection!!.instanceFollowRedirects = false
                connection!!.connectTimeout = 20_000
                connection!!.readTimeout = 120_000
                connection!!.setRequestProperty("User-Agent", activity.webView.settings.userAgentString)
                connection!!.setRequestProperty(
                    "Accept",
                    "application/vnd.android.package-archive,application/octet-stream,*/*"
                )
                connection!!.connect()

                val code = connection!!.responseCode

                if (code in 300..399) {
                    val location = connection!!.getHeaderField("Location")
                    connection!!.disconnect()
                    connection = null

                    if (location.isNullOrBlank()) {
                        throw IOException("redirect_without_location")
                    }

                    currentUrl = java.net.URL(urlObj, location).toString()
                    if (!currentUrl.startsWith("https://", ignoreCase = true)) {
                        throw IOException("insecure_redirect")
                    }

                    redirects++
                    continue
                }

                if (code !in 200..299) {
                    throw IOException("http_$code")
                }

                val updateDir = File(context.cacheDir, "apk_updates").apply { mkdirs() }
                tempFile = File(updateDir, "Hesaplayici-update.apk.tmp")
                val finalFile = File(updateDir, "Hesaplayici-update.apk")

                if (tempFile!!.exists()) tempFile!!.delete()
                if (finalFile.exists()) finalFile.delete()

                connection!!.inputStream.use { input ->
                    FileOutputStream(tempFile!!).use { output ->
                        val buffer = ByteArray(64 * 1024)
                        var total = 0L

                        while (true) {
                            val read = input.read(buffer)
                            if (read < 0) break

                            total += read
                            if (total > 200L * 1024L * 1024L) {
                                throw IOException("apk_too_large")
                            }

                            output.write(buffer, 0, read)
                        }

                        output.fd.sync()
                    }
                }

                connection!!.disconnect()
                connection = null

                if (!tempFile!!.renameTo(finalFile)) {
                    throw IOException("apk_finalize_failed")
                }

                tempFile = null

                runOnUiThread {
                    launchDownloadedApkInstaller(finalFile)
                }

                return@Thread
            }

            throw IOException("too_many_redirects")
        } catch (e: Exception) {
            try { tempFile?.delete() } catch (_: Exception) {}
            try { connection?.disconnect() } catch (_: Exception) {}

            Log.e(TAG, "installApkFromUrl failed", e)

            runOnUiThread {
                Toast.makeText(
                    context,
                    "APK indirilemedi: ${e.message ?: "bilinmeyen hata"}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }.start()
}

private fun launchDownloadedApkInstaller(file: File) {
    if (!file.exists()) {
        Toast.makeText(context, "İndirilen APK bulunamadı.", Toast.LENGTH_LONG).show()
        return
    }

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
        !context.packageManager.canRequestPackageInstalls()
    ) {
        pendingApkInstallFile = file

        startActivity(
            Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}")
            )
        )
        return
    }

    pendingApkInstallFile = null

    val uri = FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        file
    )

    val intent = Intent(Intent.ACTION_VIEW).apply {
        setDataAndType(uri, "application/vnd.android.package-archive")
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }

    context.startActivity(intent)
}

fun onResumeApkInstall() {
    val file = pendingApkInstallFile ?: return

    if (!file.exists()) {
        pendingApkInstallFile = null
        return
    }

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
        !context.packageManager.canRequestPackageInstalls()
    ) {
        return
    }

    pendingApkInstallFile = null
    launchDownloadedApkInstaller(file)
}
