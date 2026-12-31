package com.glasslauncher.system

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.widget.Toast
import kotlin.math.roundToInt

class SystemControls(private val context: Context) {

    private val audio = context.getSystemService(AudioManager::class.java)
    private val camera = context.getSystemService(CameraManager::class.java)

    private val torchId: String? = runCatching {
        camera.cameraIdList.firstOrNull { id ->
            val c = camera.getCameraCharacteristics(id)
            c.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true &&
                c.get(CameraCharacteristics.LENS_FACING) == CameraCharacteristics.LENS_FACING_BACK
        }
    }.getOrNull()

    val hasTorch: Boolean get() = torchId != null

    fun openWifi() {
        // Android 10+ does not let apps toggle Wi-Fi, so show the system panel.
        val action = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            Settings.Panel.ACTION_WIFI
        } else {
            Settings.ACTION_WIFI_SETTINGS
        }
        open(Intent(action))
    }

    fun openBluetooth() = open(Intent(Settings.ACTION_BLUETOOTH_SETTINGS))

    fun requestBrightnessAccess() = open(
        Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS, Uri.parse("package:${context.packageName}"))
    )

    private fun open(intent: Intent) {
        runCatching { context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
            .onFailure { Toast.makeText(context, "Not available on this device", Toast.LENGTH_SHORT).show() }
    }

    fun volume(): Float =
        audio.getStreamVolume(AudioManager.STREAM_MUSIC).toFloat() /
            audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)

    fun setVolume(level: Float) {
        val max = audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
        runCatching { audio.setStreamVolume(AudioManager.STREAM_MUSIC, (level * max).roundToInt(), 0) }
    }

    fun canWriteBrightness(): Boolean = Settings.System.canWrite(context)

    fun brightness(): Float =
        Settings.System.getInt(context.contentResolver, Settings.System.SCREEN_BRIGHTNESS, 128) / 255f

    /** System-wide with permission; otherwise only while the launcher is on screen. */
    fun setBrightness(activity: Activity, level: Float) {
        val global = canWriteBrightness()
        if (global) {
            val resolver = context.contentResolver
            Settings.System.putInt(
                resolver,
                Settings.System.SCREEN_BRIGHTNESS_MODE,
                Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL,
            )
            Settings.System.putInt(
                resolver,
                Settings.System.SCREEN_BRIGHTNESS,
                (level * 255).roundToInt().coerceIn(1, 255),
            )
        }
        activity.window.attributes = activity.window.attributes.apply {
            screenBrightness = if (global) -1f else level.coerceIn(0.02f, 1f)
        }
    }

    /** Reports torch changes, including ones made elsewhere. Returns an unregister function. */
    fun observeTorch(onChange: (Boolean) -> Unit): () -> Unit {
        val callback = object : CameraManager.TorchCallback() {
            override fun onTorchModeChanged(cameraId: String, enabled: Boolean) {
                if (cameraId == torchId) onChange(enabled)
            }
        }
        camera.registerTorchCallback(callback, Handler(Looper.getMainLooper()))
        return { camera.unregisterTorchCallback(callback) }
    }

    fun setTorch(on: Boolean) {
        val id = torchId ?: return
        runCatching { camera.setTorchMode(id, on) }
            .onFailure { Toast.makeText(context, "Camera is in use", Toast.LENGTH_SHORT).show() }
    }
}
