package com.glasslauncher.ui.library

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.glasslauncher.data.AppCategory
import com.glasslauncher.data.AppInfo
import com.glasslauncher.ui.components.AppIcon
import com.glasslauncher.ui.components.Glyph
import com.glasslauncher.ui.components.GlyphIcon
import com.glasslauncher.ui.components.LiquidGlassSurface
import com.glasslauncher.ui.home.Scrim

@Composable
fun AppLibrary(
    apps: List<AppInfo>,
    onOpenSearch: () -> Unit,
    onOpenFolder: (AppCategory) -> Unit,
    onClick: (AppInfo, Rect) -> Unit,
) {
    val groups = remember(apps) { apps.groupBy { it.category }.toSortedMap().toList() }
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            LiquidGlassSurface(Modifier.fillMaxWidth(), CircleShape) {
                Row(
                    Modifier.fillMaxWidth().clickable(onClick = onOpenSearch).padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    GlyphIcon(Glyph.SEARCH, 18.dp)
                    Spacer(Modifier.width(10.dp))
                    Text("App Library", color = Color.White)
                }
            }
        }
        items(groups, key = { it.first }) { (category, members) ->
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                LiquidGlassSurface(Modifier.fillMaxWidth().aspectRatio(1f)) {
                    FolderPreview(members, { onOpenFolder(category) }, onClick)
                }
                Text(category.title, color = Color.White, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
            }
        }
    }
}

/** 2x2 preview. With more than four apps, the last cell is a mini cluster that opens the folder. */
@Composable
private fun FolderPreview(apps: List<AppInfo>, onOpen: () -> Unit, onClick: (AppInfo, Rect) -> Unit) {
    val overflow = apps.size > 4
    Column(Modifier.fillMaxSize().clickable(onClick = onOpen).padding(10.dp)) {
        repeat(2) { row ->
            Row(Modifier.weight(1f).fillMaxWidth()) {
                repeat(2) { column ->
                    val i = row * 2 + column
                    Box(Modifier.weight(1f).aspectRatio(1f), contentAlignment = Alignment.Center) {
                        if (overflow && i == 3) {
                            MiniCluster(apps.drop(3).take(4), onOpen)
                        } else {
                            apps.getOrNull(i)?.let { AppIcon(it, 54.dp, showLabel = false, onClick = onClick) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniCluster(apps: List<AppInfo>, onOpen: () -> Unit) {
    Column(Modifier.clickable(onClick = onOpen), verticalArrangement = Arrangement.spacedBy(3.dp)) {
        apps.chunked(2).forEach { pair ->
            Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                pair.forEach { app ->
                    AppIcon(app, 25.dp, showLabel = false) { _, _ -> onOpen() }
                }
            }
        }
    }
}

@Composable
fun CategoryFolder(
    category: AppCategory,
    apps: List<AppInfo>,
    onDismiss: () -> Unit,
    onClick: (AppInfo, Rect) -> Unit,
) {
    Scrim(onDismiss) {
        Column(
            Modifier.fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(category.title, color = Color.White, fontSize = 26.sp, modifier = Modifier.padding(bottom = 16.dp))
            LiquidGlassSurface(Modifier.fillMaxWidth().heightIn(max = 460.dp)) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                ) {
                    items(apps, key = { it.key }) { app ->
                        AppIcon(app, 62.dp, showLabel = true, onClick = onClick)
                    }
                }
            }
        }
    }
}
