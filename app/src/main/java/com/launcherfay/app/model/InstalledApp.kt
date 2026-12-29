package com.launcherfay.app.model

import android.content.Context
import android.content.Intent

data class InstalledApp(
    val packageName: String,
    val label: String
)

data class RecentAppEntry(
    val packageName: String,
    val label: String,
    val spaceId: Long?,
    val spaceName: String?,
    val annotation: String? = null
)

fun loadInstalledApps(context: Context): List<InstalledApp> {
    val pm = context.packageManager
    val launcherIntent = Intent(Intent.ACTION_MAIN).apply {
        addCategory(Intent.CATEGORY_LAUNCHER)
    }
    return pm.queryIntentActivities(launcherIntent, 0)
        .asSequence()
        .mapNotNull { resolveInfo ->
            val packageName = resolveInfo.activityInfo?.packageName ?: return@mapNotNull null
            if (packageName == context.packageName) return@mapNotNull null
            val label = resolveInfo.loadLabel(pm)?.toString()?.takeIf { it.isNotBlank() } ?: packageName
            InstalledApp(packageName = packageName, label = label)
        }
        .distinctBy { it.packageName }
        .sortedBy { it.label.lowercase() }
        .toList()
}

fun loadAppIcon(context: Context, packageName: String): android.graphics.drawable.Drawable? {
    return try {
        context.packageManager.getApplicationIcon(packageName)
    } catch (e: Exception) {
        null
    }
}

fun phantom(packageName: String, label: String): InstalledApp =
    InstalledApp(packageName = packageName, label = label)
