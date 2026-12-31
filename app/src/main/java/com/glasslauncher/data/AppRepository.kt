package com.glasslauncher.data

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.LauncherActivityInfo
import android.content.pm.LauncherApps
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.drawable.AdaptiveIconDrawable
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.os.Process
import android.os.UserHandle
import android.provider.MediaStore
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import java.util.concurrent.ConcurrentHashMap

private const val ICON_PX = 144

class AppRepository(private val context: Context) {

    private val launcherApps = context.getSystemService(LauncherApps::class.java)
    private val iconCache = ConcurrentHashMap<String, ImageBitmap>()

    /** Emits the app list now and after every install, update or removal. Work runs on IO. */
    fun observeApps(): Flow<List<AppInfo>> = callbackFlow {
        fun changed(packageName: String?) {
            if (packageName != null) iconCache.keys.removeAll { it.startsWith("$packageName/") }
            trySend(Unit)
        }
        val callback = object : LauncherApps.Callback() {
            override fun onPackageAdded(packageName: String, user: UserHandle) = changed(packageName)
            override fun onPackageChanged(packageName: String, user: UserHandle) = changed(packageName)
            override fun onPackageRemoved(packageName: String, user: UserHandle) = changed(packageName)
            override fun onPackagesAvailable(names: Array<out String>, user: UserHandle, replacing: Boolean) =
                changed(null)
            override fun onPackagesUnavailable(names: Array<out String>, user: UserHandle, replacing: Boolean) =
                changed(null)
        }
        launcherApps.registerCallback(callback, Handler(Looper.getMainLooper()))
        trySend(Unit)
        awaitClose { launcherApps.unregisterCallback(callback) }
    }.conflate().map { loadApps() }.flowOn(Dispatchers.IO)

    private fun loadApps(): List<AppInfo> =
        launcherApps.getActivityList(null, Process.myUserHandle())
            .filter { it.componentName.packageName != context.packageName }
            .map { info ->
                val key = info.componentName.flattenToString()
                AppInfo(
                    key = key,
                    label = info.label.toString(),
                    component = info.componentName,
                    category = categoryOf(info),
                    icon = iconCache.getOrPut(key) { render(info.getIcon(0)) },
                )
            }
            .sortedBy { it.label.lowercase() }

    fun defaultDockKeys(apps: List<AppInfo>): List<String> {
        val intents = listOf(
            Intent(Intent.ACTION_DIAL),
            Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:")),
            Intent(Intent.ACTION_VIEW, Uri.parse("https://example.com")).addCategory(Intent.CATEGORY_BROWSABLE),
            Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA),
        )
        return intents.mapNotNull { intent ->
            val pkg = context.packageManager
                .resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)?.activityInfo?.packageName
            apps.firstOrNull { it.component.packageName == pkg }?.key
        }.distinct()
    }

    private fun render(drawable: Drawable): ImageBitmap {
        val bitmap = Bitmap.createBitmap(ICON_PX, ICON_PX, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        if (drawable is AdaptiveIconDrawable) {
            // Adaptive layers are 150% of the visible area; draw them oversized to fill the squircle.
            val bleed = ICON_PX / 4
            listOfNotNull(drawable.background, drawable.foreground).forEach { layer ->
                layer.setBounds(-bleed, -bleed, ICON_PX + bleed, ICON_PX + bleed)
                layer.draw(canvas)
            }
        } else {
            canvas.drawColor(Color.WHITE)
            val pad = ICON_PX / 10
            drawable.setBounds(pad, pad, ICON_PX - pad, ICON_PX - pad)
            drawable.draw(canvas)
        }
        return bitmap.asImageBitmap().also { it.prepareToDraw() }
    }

    private fun categoryOf(info: LauncherActivityInfo): AppCategory =
        when (info.applicationInfo.category) {
            ApplicationInfo.CATEGORY_SOCIAL -> AppCategory.SOCIAL
            ApplicationInfo.CATEGORY_PRODUCTIVITY -> AppCategory.PRODUCTIVITY
            ApplicationInfo.CATEGORY_AUDIO, ApplicationInfo.CATEGORY_VIDEO -> AppCategory.ENTERTAINMENT
            ApplicationInfo.CATEGORY_IMAGE -> AppCategory.CREATIVITY
            ApplicationInfo.CATEGORY_GAME -> AppCategory.GAMES
            ApplicationInfo.CATEGORY_MAPS -> AppCategory.TRAVEL
            ApplicationInfo.CATEGORY_NEWS -> AppCategory.NEWS
            else -> {
                val system = info.applicationInfo.flags and ApplicationInfo.FLAG_SYSTEM != 0
                if (system) AppCategory.UTILITIES else AppCategory.OTHER
            }
        }
}
