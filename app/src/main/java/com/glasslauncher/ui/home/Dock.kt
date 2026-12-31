package com.glasslauncher.ui.home

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.unit.dp
import com.glasslauncher.data.AppInfo
import com.glasslauncher.data.DOCK_SIZE
import com.glasslauncher.ui.components.LiquidGlassSurface

@Composable
fun Dock(apps: List<AppInfo>, drag: DragState, onClick: (AppInfo, Rect) -> Unit) {
    LiquidGlassSurface(
        modifier = Modifier
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .fillMaxWidth()
            .height(92.dp),
        shape = RoundedCornerShape(34.dp),
    ) {
        IconField(
            apps = apps,
            columns = DOCK_SIZE,
            rows = 1,
            firstIndex = 0,
            inDock = true,
            drag = drag,
            onClick = onClick,
            modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
        )
    }
}
