package com.glasslauncher.ui.control

import android.app.Activity
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.glasslauncher.system.SystemControls
import com.glasslauncher.ui.components.Glyph
import com.glasslauncher.ui.components.GlyphIcon
import com.glasslauncher.ui.components.LiquidGlassSurface
import com.glasslauncher.ui.home.Scrim

@Composable
fun ControlCenter(onDismiss: () -> Unit) {
    val context = LocalContext.current
    val controls = remember { SystemControls(context) }
    var brightness by remember { mutableFloatStateOf(controls.brightness()) }
    var volume by remember { mutableFloatStateOf(controls.volume()) }
    var canWrite by remember { mutableStateOf(controls.canWriteBrightness()) }
    var torch by remember { mutableStateOf(false) }
    val dismiss by rememberUpdatedState(onDismiss)

    DisposableEffect(controls) {
        val stop = controls.observeTorch { torch = it }
        onDispose { stop() }
    }
    // Refresh after returning from a settings screen.
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        canWrite = controls.canWriteBrightness()
        brightness = controls.brightness()
        volume = controls.volume()
    }

    val swipeUp = Modifier.pointerInput(Unit) {
        var total = 0f
        detectVerticalDragGestures(onDragStart = { total = 0f }) { change, amount ->
            total += amount
            change.consume()
            if (total < -64.dp.toPx()) dismiss()
        }
    }

    Scrim(onDismiss, swipeUp) {
        Column(
            Modifier.fillMaxSize().statusBarsPadding().padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Tile(Glyph.WIFI, "Wi-Fi", false, Modifier.weight(1f), controls::openWifi)
                Tile(Glyph.BLUETOOTH, "Bluetooth", false, Modifier.weight(1f), controls::openBluetooth)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                VerticalSlider(Glyph.SUN, brightness, Modifier.weight(1f)) {
                    brightness = it
                    controls.setBrightness(context as Activity, it)
                }
                VerticalSlider(Glyph.SPEAKER, volume, Modifier.weight(1f)) {
                    volume = it
                    controls.setVolume(it)
                }
            }
            if (controls.hasTorch) {
                Tile(Glyph.FLASHLIGHT, if (torch) "Flashlight on" else "Flashlight", torch, Modifier.fillMaxWidth()) {
                    controls.setTorch(!torch)
                }
            }
            if (!canWrite) {
                LiquidGlassSurface(Modifier.fillMaxWidth()) {
                    Text(
                        "Brightness only affects this screen. Tap to allow system-wide control.",
                        color = Color.White,
                        fontSize = 13.sp,
                        modifier = Modifier.clickable { controls.requestBrightnessAccess() }.padding(16.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun Tile(glyph: Glyph, label: String, active: Boolean, modifier: Modifier, onClick: () -> Unit) {
    LiquidGlassSurface(modifier.height(96.dp)) {
        Column(
            Modifier
                .fillMaxSize()
                .background(if (active) Color.White.copy(alpha = 0.85f) else Color.Transparent)
                .clickable(onClick = onClick)
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            val color = if (active) Color.Black else Color.White
            GlyphIcon(glyph, 30.dp, color)
            Spacer(Modifier.height(8.dp))
            Text(label, color = color, fontSize = 13.sp)
        }
    }
}

@Composable
private fun VerticalSlider(glyph: Glyph, value: Float, modifier: Modifier, onChange: (Float) -> Unit) {
    val change by rememberUpdatedState(onChange)
    LiquidGlassSurface(
        modifier = modifier
            .height(200.dp)
            .pointerInput(Unit) {
                awaitEachGesture {
                    fun level(y: Float) = (1f - y / size.height).coerceIn(0f, 1f)
                    val down = awaitFirstDown()
                    down.consume()
                    change(level(down.position.y))
                    drag(down.id) {
                        it.consume()
                        change(level(it.position.y))
                    }
                }
            },
        shape = RoundedCornerShape(32.dp),
    ) {
        Box(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(200.dp * value.coerceIn(0f, 1f))
                .background(Color.White.copy(alpha = 0.8f))
        )
        Box(Modifier.align(Alignment.BottomCenter).padding(bottom = 18.dp)) {
            GlyphIcon(glyph, 28.dp, if (value > 0.2f) Color.DarkGray else Color.White)
        }
    }
}
