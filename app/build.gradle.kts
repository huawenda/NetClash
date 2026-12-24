import java.net.URL

plugins {
    kotlin("android")
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    buildFeatures {
        compose = true
    }
}

dependencies {
    compileOnly(project(":hideapi"))

    implementation(project(":core"))
    implementation(project(":service"))
    implementation(project(":design"))
    implementation(project(":common"))

    implementation(libs.kotlin.coroutine)
    implementation(libs.androidx.core)
    implementation(libs.androidx.activity)
    implementation(libs.quickie.bundled)

    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.compose.animation)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.adaptive)
    implementation(libs.androidx.window.core)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)

    implementation(libs.miuix.ui)
    implementation(libs.miuix.preference)
    implementation(libs.miuix.icons)
}

tasks.getByName("clean", type = Delete::class) {
    delete(file("release"))
}

val geoFilesDownloadDir = "src/main/assets"

task("downloadGeoFiles") {

    val geoFilesUrls = mapOf(
        "https://github.com/MetaCubeX/meta-rules-dat/releases/download/latest/geoip.metadb" to "geoip.metadb",
        "https://github.com/MetaCubeX/meta-rules-dat/releases/download/latest/geosite.dat" to "geosite.dat",
        // "https://github.com/MetaCubeX/meta-rules-dat/releases/download/latest/country.mmdb" to "country.mmdb",
        "https://github.com/MetaCubeX/meta-rules-dat/releases/download/latest/GeoLite2-ASN.mmdb" to "ASN.mmdb",
        "https://github.com/MetaCubeX/meta-rules-dat/releases/download/latest/BundleMRS.7z" to "BundleMRS.7z",
    )

    doLast {
        // 已存在且体积正常的 geo 文件跳过下载：该任务每次 assemble 都会执行，
        // 网络不稳时直接覆盖会截断文件（如 geoip.metadb 只写了一半），导致内核启动失败。
        val minValidSize = 100 * 1024L
        geoFilesUrls.forEach { (downloadUrl, outputFileName) ->
            val outputPath = file("$geoFilesDownloadDir/$outputFileName")
            outputPath.parentFile.mkdirs()
            if (outputPath.exists() && outputPath.length() > minValidSize) {
                println("$outputFileName exists, skip download")
                return@forEach
            }
            val tmpPath = file("$outputPath.absolutePath.tmp")
            try {
                val conn = URL(downloadUrl).openConnection()
                conn.connectTimeout = 30_000
                conn.readTimeout = 120_000
                val expected = conn.contentLengthLong
                conn.getInputStream().use { input ->
                    tmpPath.outputStream().use { out -> input.copyTo(out) }
                }
                val actual = tmpPath.length()
                if (actual <= minValidSize || (expected > 0 && actual != expected)) {
                    error("Incomplete download for $outputFileName: $actual / $expected bytes")
                }
                if (outputPath.exists()) outputPath.delete()
                if (!tmpPath.renameTo(outputPath)) {
                    tmpPath.copyTo(outputPath, overwrite = true)
                    tmpPath.delete()
                }
                println("$outputFileName downloaded to $outputPath ($actual bytes)")
            } finally {
                if (tmpPath.exists()) tmpPath.delete()
            }
        }
    }
}

afterEvaluate {
    val downloadGeoFilesTask = tasks["downloadGeoFiles"]

    tasks.forEach {
        if (it.name.startsWith("assemble")) {
            it.dependsOn(downloadGeoFilesTask)
        }
    }
}

tasks.getByName("clean", type = Delete::class) {
    delete(file(geoFilesDownloadDir))
}
