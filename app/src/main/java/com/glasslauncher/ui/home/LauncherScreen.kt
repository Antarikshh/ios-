package com.glasslauncher.ui.home

import android.app.ActivityOptions
import android.content.Context
import android.content.pm.LauncherApps
import android.os.Process
import android.view.View
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.glasslauncher.LauncherViewModel
import com.glasslauncher.data.AppCategory
import com.glasslauncher.data.AppInfo
import com.glasslauncher.data.COLUMNS
import com.glasslauncher.data.PAGE_SIZE
import com.glasslauncher.data.ROWS
import com.glasslauncher.ui.components.Glyph
import com.glasslauncher.ui.components.GlyphIcon
import com.glasslauncher.ui.components.LiquidGlassSurface
import com.glasslauncher.ui.components.Squircle
import com.glasslauncher.ui.control.ControlCenter
import com.glasslauncher.ui.library.AppLibrary
import com.glasslauncher.ui.library.CategoryFolder
import com.glasslauncher.ui.search.Spotlight
import com.glasslauncher.ui.theme.Motion
import kotlinx.coroutines.delay

private sealed interface Overlay {
    data object None : Overlay
    data object Search : Overlay
    data object Control : Overlay
    data class Folder(val category: AppCategory) : Overlay
}

@Composable
fun LauncherScreen(viewModel: LauncherViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val homeSignal by viewModel.homeSignal.collectAsStateWithLifecycle()
    val latest by rememberUpdatedState(state)
    val context = LocalContext.current
    val view = LocalView.current
    val haptics = LocalHapticFeedback.current
    val density = LocalDensity.current
    val drag = remember { DragState() }
    var overlay by remember { mutableStateOf<Overlay>(Overlay.None) }
    var width by remember { mutableStateOf(0) }

    val homePages by remember { derivedStateOf { maxOf(1, (latest.grid.size + PAGE_SIZE - 1) / PAGE_SIZE) } }
    // The extra last page is the App Library.
    val pager = rememberPagerState { homePages + 1 }

    val launch: (AppInfo, Rect) -> Unit = { app, bounds ->
        overlay = Overlay.None
        launchApp(context, view, app, bounds)
    }

    LaunchedEffect(homeSignal) {
        if (homeSignal > 0) {
            overlay = Overlay.None
            drag.jiggling = false
            pager.animateScrollToPage(0, animationSpec = Motion.spec())
        }
    }

    // A launcher never exits on Back.
    BackHandler {
        when {
            overlay != Overlay.None -> overlay = Overlay.None
            drag.jiggling -> drag.jiggling = false
        }
    }

    // Holding a dragged icon at a screen edge turns the page.
    val edge by remember {
        derivedStateOf {
            val margin = with(density) { 28.dp.toPx() }
            when {
                drag.dragged == null -> 0
                drag.position.x < margin -> -1
                drag.position.x > width - margin -> 1
                else -> 0
            }
        }
    }
    LaunchedEffect(edge) {
        while (edge != 0) {
            delay(550)
            val next = (pager.currentPage + edge).coerceIn(0, homePages - 1)
            pager.animateScrollToPage(next, animationSpec = Motion.spec())
        }
    }

    Box(Modifier.fillMaxSize().onSizeChanged { width = it.width }.background(Color.Black.copy(alpha = 0.10f))) {
        Column(
            Modifier
                .fillMaxSize()
                .iconDragGestures(
                    state = drag,
                    appAt = { slot -> (if (slot.inDock) latest.dock else latest.grid).getOrNull(slot.index) },
                    onLongPress = { haptics.performHapticFeedback(HapticFeedbackType.LongPress) },
                    onHover = viewModel::moveIcon,
                    onDrop = viewModel::saveLayout,
                )
                .pointerInput(Unit) { detectTapGestures { drag.jiggling = false } }
        ) {
            Box(Modifier.statusBarsPadding().fillMaxWidth().height(40.dp).padding(horizontal = 16.dp)) {
                if (drag.jiggling) {
                    LiquidGlassSurface(Modifier.align(Alignment.CenterEnd), CircleShape) {
                        Text(
                            "Done",
                            color = Color.White,
                            fontSize = 14.sp,
                            modifier = Modifier
                                .clickable { drag.jiggling = false }
                                .padding(horizontal = 16.dp, vertical = 6.dp),
                        )
                    }
                }
            }

            HorizontalPager(
                state = pager,
                modifier = Modifier.weight(1f),
                flingBehavior = PagerDefaults.flingBehavior(pager, snapAnimationSpec = Motion.spec()),
            ) { page ->
                if (page < homePages) {
                    IconField(
                        apps = state.grid.drop(page * PAGE_SIZE).take(PAGE_SIZE),
                        columns = COLUMNS,
                        rows = ROWS,
                        firstIndex = page * PAGE_SIZE,
                        inDock = false,
                        drag = drag,
                        onClick = launch,
                        modifier = Modifier
                            .fillMaxSize()
                            .pullDown(enabled = !drag.jiggling) { overlay = Overlay.Control }
                            .padding(horizontal = 12.dp),
                    )
                } else {
                    AppLibrary(
                        apps = state.all,
                        onOpenSearch = { overlay = Overlay.Search },
                        onOpenFolder = { overlay = Overlay.Folder(it) },
                        onClick = launch,
                    )
                }
            }

            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(6.dp)) {
                    repeat(homePages + 1) { i ->
                        val alpha = if (pager.currentPage == i) 1f else 0.4f
                        Box(Modifier.size(7.dp).clip(CircleShape).background(Color.White.copy(alpha = alpha)))
                    }
                }
                LiquidGlassSurface(shape = CircleShape) {
                    Row(
                        Modifier
                            .clickable { overlay = Overlay.Search }
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        GlyphIcon(Glyph.SEARCH, 13.dp)
                        Spacer(Modifier.width(6.dp))
                        Text("Search", color = Color.White, fontSize = 13.sp)
                    }
                }
            }

            Dock(state.dock, drag, launch)
        }

        DragGhost(drag)

        AnimatedVisibility(
            visible = overlay == Overlay.Search,
            enter = fadeIn(Motion.spec()) + slideInVertically(Motion.spec()) { -it / 12 },
            exit = fadeOut(),
        ) {
            Spotlight(state.all, onDismiss = { overlay = Overlay.None }, onClick = launch)
        }

        AnimatedVisibility(
            visible = overlay == Overlay.Control,
            enter = fadeIn() + slideInVertically(Motion.spec()) { -it / 3 },
            exit = fadeOut() + slideOutVertically(Motion.spec()) { -it / 3 },
        ) {
            ControlCenter(onDismiss = { overlay = Overlay.None })
        }

        // Remember the last folder so it can still draw while animating out.
        var lastFolder by remember { mutableStateOf(AppCategory.OTHER) }
        (overlay as? Overlay.Folder)?.let { lastFolder = it.category }
        AnimatedVisibility(
            visible = overlay is Overlay.Folder,
            enter = fadeIn() + scaleIn(Motion.spec(), initialScale = 0.85f),
            exit = fadeOut() + scaleOut(Motion.spec(), targetScale = 0.85f),
        ) {
            CategoryFolder(
                category = lastFolder,
                apps = state.all.filter { it.category == lastFolder },
                onDismiss = { overlay = Overlay.None },
                onClick = launch,
            )
        }
    }
}

/** Full-screen dimmed layer for overlays. Taps outside the content dismiss it. */
@Composable
fun Scrim(onDismiss: () -> Unit, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Box(
        Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.55f))
            .clickable(remember { MutableInteractionSource() }, indication = null, onClick = onDismiss)
            .then(modifier)
    ) { content() }
}

@Composable
private fun DragGhost(drag: DragState) {
    val app = drag.dragged ?: return
    val half = with(LocalDensity.current) { 31.dp.roundToPx() }
    androidx.compose.foundation.Image(
        bitmap = app.icon,
        contentDescription = null,
        modifier = Modifier
            .offset { IntOffset(drag.position.x.toInt() - half, drag.position.y.toInt() - half) }
            .size(62.dp)
            .graphicsLayer {
                scaleX = 1.15f
                scaleY = 1.15f
            }
            .clip(Squircle),
    )
}

@Composable
private fun Modifier.pullDown(enabled: Boolean, onPull: () -> Unit): Modifier {
    if (!enabled) return this
    val action by rememberUpdatedState(onPull)
    return pointerInput(Unit) {
        var total = 0f
        var fired = false
        detectVerticalDragGestures(
            onDragStart = {
                total = 0f
                fired = false
            },
        ) { change, amount ->
            total += amount
            change.consume()
            if (!fired && total > 64.dp.toPx()) {
                fired = true
                action()
            }
        }
    }
}

private fun launchApp(context: Context, view: View, app: AppInfo, bounds: Rect) {
    val left = bounds.left.toInt()
    val top = bounds.top.toInt()
    val w = bounds.width.toInt()
    val h = bounds.height.toInt()
    // Zoom out of the tapped icon.
    val options = ActivityOptions.makeScaleUpAnimation(view, left, top, w, h).toBundle()
    val origin = IntArray(2).also(view::getLocationOnScreen)
    val source = android.graphics.Rect(origin[0] + left, origin[1] + top, origin[0] + left + w, origin[1] + top + h)
    runCatching {
        context.getSystemService(LauncherApps::class.java)
            .startMainActivity(app.component, Process.myUserHandle(), source, options)
    }.onFailure {
        Toast.makeText(context, "Could not open ${app.label}", Toast.LENGTH_SHORT).show()
    }
}
