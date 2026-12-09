package com.rhf.devicemanager.scanner

import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.InputStream
import java.security.MessageDigest
import java.util.zip.ZipFile

data class ScanReport(val packageName:String="Unknown", val versionName:String="Unknown", val versionCode:Long=0, val permissions:List<String> = emptyList(), val sha256:String="", val exportedComponents:Int=0, val suspiciousUrls:Int=0, val status:String="UNKNOWN", val notes:List<String> = emptyList())

class ApkScanner(private val context: Context) {
    suspend fun scan(uri: Uri): ScanReport = withContext(Dispatchers.IO) {
        val resolver=context.contentResolver
        val temp=context.cacheDir.resolve("scan-${System.nanoTime()}.apk")
        resolver.openInputStream(uri).use { input -> requireNotNull(input) { "APK tidak dapat dibaca" }; temp.outputStream().use { out -> input!!.copyTo(out) } }
        try {
            val pm=context.packageManager
            val info=pm.getPackageArchiveInfo(temp.absolutePath, PackageManager.GET_PERMISSIONS or PackageManager.GET_ACTIVITIES or PackageManager.GET_SERVICES or PackageManager.GET_RECEIVERS or PackageManager.GET_PROVIDERS)
                ?: return@withContext ScanReport(notes=listOf("File bukan APK valid atau metadata tidak dapat dibaca"))
            val appInfo = info.applicationInfo
                ?: return@withContext ScanReport(
                    notes = listOf("Metadata aplikasi tidak tersedia")
                )
            appInfo.sourceDir = temp.absolutePath
            appInfo.publicSourceDir = temp.absolutePath
            val permissions = info.requestedPermissions?.toList().orEmpty()
            val notes=mutableListOf<String>()
            val dangerous=permissions.count { it in setOf("android.permission.READ_SMS","android.permission.RECEIVE_SMS","android.permission.RECORD_AUDIO","android.permission.CAMERA","android.permission.ACCESS_FINE_LOCATION","android.permission.REQUEST_INSTALL_PACKAGES","android.permission.SYSTEM_ALERT_WINDOW") }
            if (dangerous >= 3) notes += "Kombinasi permission sensitif perlu ditinjau"
            val urls=runCatching { ZipFile(temp).use { z -> z.entries().asSequence().filter { !it.isDirectory && it.size in 1..5_000_000 }.sumOf { e -> z.getInputStream(e).bufferedReader().use { r -> Regex("https?://[^\\s\\\"']+").findAll(r.readText()).count() } } } }.getOrDefault(0)
            if (urls > 0) notes += "$urls URL tertanam terdeteksi; ini bukan bukti malware"
            val risk=when { dangerous >= 4 || urls >= 10 -> "HIGH RISK"; dangerous >= 2 || urls > 0 -> "SUSPICIOUS"; else -> "SAFE" }
            ScanReport(info.packageName, info.versionName ?: "Unknown", info.longVersionCode, permissions, sha256(temp), listOf(info.activities,info.services,info.receivers,info.providers).sumOf { it?.count { c -> c.exported } ?: 0 }, urls, risk, notes)
        } finally { temp.delete() }
    }
    private fun sha256(file:java.io.File):String { val md=MessageDigest.getInstance("SHA-256"); file.inputStream().use { i -> val b=ByteArray(8192); while(true){val n=i.read(b); if(n<0)break; md.update(b,0,n)} }; return md.digest().joinToString("") { "%02x".format(it) } }
}
