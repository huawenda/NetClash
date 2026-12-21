package com.github.kr328.clash

import android.app.Application
import android.content.Context
import com.github.kr328.clash.common.Global
import com.github.kr328.clash.common.compat.currentProcessName
import com.github.kr328.clash.common.log.Log
import com.github.kr328.clash.remote.Remote
import com.github.kr328.clash.service.util.sendServiceRecreated
import com.github.kr328.clash.util.clashDir
import java.io.File
import java.io.FileOutputStream

@Suppress("unused")
class MainApplication : Application() {

    override fun attachBaseContext(base: Context?) {
        super.attachBaseContext(base)

        Global.init(this)
    }

    override fun onCreate() {
        super.onCreate()

        val processName = currentProcessName
        extractGeoFiles()

        Log.d("Process $processName started")

        if (processName == packageName) {
            Remote.launch()
        } else {
            sendServiceRecreated()
        }
    }

    private fun extractGeoFiles() {
        clashDir.mkdirs()

        val updateDate = packageManager.getPackageInfo(packageName, 0).lastUpdateTime
        val geoAssets = listOf(
            "geoip.metadb" to "geoip.metadb",
            "geosite.dat" to "geosite.dat",
            "ASN.mmdb" to "ASN.mmdb",
            "BundleMRS.7z" to "BundleMRS.7z",
        )
        for ((assetName, fileName) in geoAssets) {
            val target = File(clashDir, fileName)
            if (target.exists() && target.length() > 0L && target.lastModified() >= updateDate) {
                continue
            }
            // 主进程与 :background 进程会同时执行这里：先写进程独占临时文件再原子重命名，
            // 避免两个进程同时写同一目标文件导致内容截断，进而让内核要么拒绝加载、要么联网重下。
            val tmp = File(clashDir, "$fileName.${android.os.Process.myPid()}.tmp")
            try {
                FileOutputStream(tmp).use { out ->
                    assets.open(assetName).use { input -> input.copyTo(out) }
                }
                if (target.exists()) target.delete()
                if (!tmp.renameTo(target)) {
                    tmp.copyTo(target, overwrite = true)
                    tmp.delete()
                }
                target.setLastModified(System.currentTimeMillis())
            } finally {
                if (tmp.exists()) tmp.delete()
            }
        }
    }

    fun finalize() {
        Global.destroy()
    }
}
