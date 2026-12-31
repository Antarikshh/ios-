package com.glasslauncher.ui.search

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.glasslauncher.data.AppInfo
import com.glasslauncher.ui.components.Glyph
import com.glasslauncher.ui.components.GlyphIcon
import com.glasslauncher.ui.components.LiquidGlassSurface
import com.glasslauncher.ui.components.Squircle
import com.glasslauncher.ui.home.Scrim

@Composable
fun Spotlight(apps: List<AppInfo>, onDismiss: () -> Unit, onClick: (AppInfo, Rect) -> Unit) {
    var query by remember { mutableStateOf("") }
    val focus = remember { FocusRequester() }
    val results = remember(query, apps) {
        val q = query.trim()
        // Names that start with the query come first.
        apps.filter { it.label.contains(q, ignoreCase = true) }
            .sortedBy { !it.label.startsWith(q, ignoreCase = true) }
    }
    LaunchedEffect(Unit) { focus.requestFocus() }

    Scrim(onDismiss) {
        Column(Modifier.fillMaxSize().statusBarsPadding().imePadding().padding(16.dp)) {
            LiquidGlassSurface(Modifier.fillMaxWidth(), CircleShape) {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    GlyphIcon(Glyph.SEARCH, 18.dp)
                    Spacer(Modifier.width(10.dp))
                    BasicTextField(
                        value = query,
                        onValueChange = { query = it },
                        singleLine = true,
                        textStyle = TextStyle(color = Color.White, fontSize = 18.sp),
                        cursorBrush = SolidColor(Color.White),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(
                            onSearch = { results.firstOrNull()?.let { onClick(it, Rect.Zero) } }
                        ),
                        modifier = Modifier.weight(1f).focusRequester(focus),
                    )
                }
            }
            LazyColumn(Modifier.padding(top = 12.dp)) {
                items(results, key = { it.key }) { app ->
                    var bounds by remember { mutableStateOf(Rect.Zero) }
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .onGloballyPositioned { bounds = it.boundsInRoot() }
                            .clickable { onClick(app, bounds) }
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Image(app.icon, contentDescription = null, Modifier.size(44.dp).clip(Squircle))
                        Spacer(Modifier.width(14.dp))
                        Text(app.label, color = Color.White, fontSize = 16.sp)
                    }
                }
            }
        }
    }
}
