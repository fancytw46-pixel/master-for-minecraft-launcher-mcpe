package com.example.data.engine

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.FileProvider
import com.example.data.model.InstalledMcpeInfo
import com.example.data.model.McpeVersionProfile
import java.io.File

object McpeDetector {

    private val candidatePackages = listOf(
        "com.mojang.minecraftpe",
        "com.mojang.minecraftpe.beta",
        "com.mojang.minecraftpe.preview",
    )

    fun detectInstalled(context: Context): InstalledMcpeInfo {
        val pm = context.packageManager
        val found = mutableListOf<Pair<String, InstalledMcpeInfo>>()

        for (pkg in candidatePackages) {
            try {
                val info = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    pm.getPackageInfo(pkg, PackageManager.PackageInfoFlags.of(0))
                } else {
                    @Suppress("DEPRECATION")
                    pm.getPackageInfo(pkg, 0)
                }
                val versionCode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    info.longVersionCode
                } else {
                    @Suppress("DEPRECATION")
                    info.versionCode.toLong()
                }
                val versionName = info.versionName
                found.add(
                    pkg to InstalledMcpeInfo(
                        isInstalled = true,
                        packageName = pkg,
                        versionName = versionName,
                        versionCode = versionCode,
                        detectedProfile = McpeVersionProfile.detectFromVersionName(versionName),
                    )
                )
            } catch (_: PackageManager.NameNotFoundException) {
                // Not installed on this device.
            }
        }

        val primary = found.firstOrNull()?.second
        return if (primary != null) {
            primary.copy(allDetectedPackages = found.map { it.first })
        } else {
            InstalledMcpeInfo(isInstalled = false)
        }
    }

    fun launchMinecraft(context: Context, packageName: String = "com.mojang.minecraftpe"): Boolean {
        val intent = context.packageManager.getLaunchIntentForPackage(packageName) ?: return false
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return try {
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun openPackInMinecraft(context: Context, storedFilePath: String, targetPackage: String?): Boolean {
        val file = File(storedFilePath)
        if (!file.exists()) return false
        return try {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/octet-stream")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
                if (!targetPackage.isNullOrBlank()) {
                    setPackage(targetPackage)
                }
            }
            if (intent.resolveActivity(context.packageManager) != null) {
                context.startActivity(intent)
                true
            } else {
                val chooser = Intent.createChooser(
                    Intent(Intent.ACTION_VIEW).apply {
                        setDataAndType(uri, "application/octet-stream")
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    },
                    "Open pack with..."
                ).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
                context.startActivity(chooser)
                true
            }
        } catch (_: Exception) {
            false
        }
    }
}
