package com.yasmin.ai.actions

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri

data class AppInfo(val label: String, val pkg: String)

object AppLauncher {

    fun installedApps(ctx: Context): List<AppInfo> {
        val pm = ctx.packageManager
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        return pm.queryIntentActivities(intent, 0)
            .map { AppInfo(it.loadLabel(pm).toString(), it.activityInfo.packageName) }
            .filter { it.pkg != ctx.packageName }
            .distinctBy { it.pkg }
            .sortedBy { it.label.lowercase() }
    }

    private val aliases = mapOf(
        "yt" to "youtube",
        "insta" to "instagram",
        "fb" to "facebook",
        "gmail" to "gmail",
        "maps" to "maps",
        "whatsapp" to "whatsapp",
        "wa" to "whatsapp",
        "camera" to "camera",
        "settings" to "settings",
        "setting" to "settings"
    )

    private fun norm(s: String) = s.lowercase().filter { it.isLetterOrDigit() }

    fun find(apps: List<AppInfo>, query: String): AppInfo? {
        var q = norm(query)
        if (q.isEmpty()) return null
        q = aliases[q] ?: q
        return apps.firstOrNull { norm(it.label) == q }
            ?: apps.firstOrNull { norm(it.label).startsWith(q) }
            ?: apps.firstOrNull { norm(it.label).contains(q) }
            ?: apps.firstOrNull { q.contains(norm(it.label)) && norm(it.label).length >= 3 }
    }

    fun launch(ctx: Context, pkg: String): Boolean {
        return try {
            val intent = ctx.packageManager.getLaunchIntentForPackage(pkg) ?: return false
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            ctx.startActivity(intent)
            true
        } catch (e: Exception) {
            false
        }
    }

    fun openYouTubeSearch(ctx: Context, query: String): Boolean {
        try {
            val app = Intent(Intent.ACTION_SEARCH)
                .setPackage("com.google.android.youtube")
                .putExtra("query", query)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            ctx.startActivity(app)
            return true
        } catch (e: Exception) {
            // YouTube app not installed -> browser fallback
        }
        return try {
            val web = Intent(
                Intent.ACTION_VIEW,
                Uri.parse("https://www.youtube.com/results?search_query=" + Uri.encode(query))
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            ctx.startActivity(web)
            true
        } catch (e: Exception) {
            false
        }
    }

    @Suppress("unused")
    fun isInstalled(ctx: Context, pkg: String): Boolean = try {
        ctx.packageManager.getPackageInfo(pkg, 0); true
    } catch (e: PackageManager.NameNotFoundException) {
        false
    }
}
