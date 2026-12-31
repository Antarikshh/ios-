package com.glasslauncher.data

import android.content.ComponentName
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.ImageBitmap

enum class AppCategory(val title: String) {
    SOCIAL("Social"),
    PRODUCTIVITY("Productivity"),
    ENTERTAINMENT("Entertainment"),
    CREATIVITY("Photo & Video"),
    GAMES("Games"),
    TRAVEL("Travel"),
    NEWS("News"),
    UTILITIES("Utilities"),
    OTHER("Other"),
}

@Immutable
data class AppInfo(
    val key: String,
    val label: String,
    val component: ComponentName,
    val category: AppCategory,
    val icon: ImageBitmap,
)
