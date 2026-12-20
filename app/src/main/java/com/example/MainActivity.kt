package com.example

import android.content.Context
import android.content.pm.ActivityInfo
import android.hardware.input.InputManager
import android.os.Bundle
import android.view.InputDevice
import android.view.KeyEvent
import android.view.MotionEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.data.AppDatabase
import com.example.data.SaveRepository
import com.example.game.GameEngine
import com.example.game.HapticManager
import com.example.game.ModalType
import com.example.game.OrientationMode
import com.example.game.SoundEngine
import com.example.ui.GameScreen
import com.example.ui.theme.EgidaTheme
import kotlin.math.abs

class MainActivity : ComponentActivity() {
    private lateinit var engine: GameEngine
    private var inputManager: InputManager? = null
    private val inputListener = object : InputManager.InputDeviceListener {
        override fun onInputDeviceAdded(deviceId: Int) = refreshGamepadStatus()
        override fun onInputDeviceRemoved(deviceId: Int) = refreshGamepadStatus()
        override fun onInputDeviceChanged(deviceId: Int) = refreshGamepadStatus()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val db = AppDatabase.getInstance(applicationContext)
        val repository = SaveRepository(db.saveDao())
        val sound = SoundEngine()
        val haptics = HapticManager(applicationContext)
        val factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return GameEngine(repository, sound, haptics) as T
            }
        }
        engine = ViewModelProvider(this, factory)[GameEngine::class.java]

        inputManager = getSystemService(Context.INPUT_SERVICE) as? InputManager
        inputManager?.registerInputDeviceListener(inputListener, null)
        refreshGamepadStatus()

        setContent {
            EgidaTheme {
                GameScreen(
                    engine = engine,
                    onApplyWindowPrefs = { mode, fullscreen ->
                        applyWindowPrefs(mode, fullscreen)
                    },
                )
            }
        }
    }

    override fun onDestroy() {
        inputManager?.unregisterInputDeviceListener(inputListener)
        super.onDestroy()
    }

    private fun refreshGamepadStatus() {
        if (!::engine.isInitialized) return
        val hasPad = InputDevice.getDeviceIds().any { id ->
            val dev = InputDevice.getDevice(id) ?: return@any false
            val src = dev.sources
            ((src and InputDevice.SOURCE_GAMEPAD) == InputDevice.SOURCE_GAMEPAD ||
                (src and InputDevice.SOURCE_JOYSTICK) == InputDevice.SOURCE_JOYSTICK) &&
                !dev.isVirtual
        }
        engine.setGamepadConnected(hasPad)
    }

    override fun dispatchGenericMotionEvent(ev: MotionEvent): Boolean {
        if (::engine.isInitialized && (ev.source and InputDevice.SOURCE_JOYSTICK) == InputDevice.SOURCE_JOYSTICK && ev.action == MotionEvent.ACTION_MOVE) {
            val rawX = ev.getAxisValue(MotionEvent.AXIS_X)
            val rawY = ev.getAxisValue(MotionEvent.AXIS_Y)
            val hatX = ev.getAxisValue(MotionEvent.AXIS_HAT_X)
            val hatY = ev.getAxisValue(MotionEvent.AXIS_HAT_Y)
            val lx = when {
                abs(rawX) > 0.15f -> rawX
                abs(hatX) > 0.25f -> hatX
                else -> 0f
            }
            val ly = when {
                abs(rawY) > 0.15f -> rawY
                abs(hatY) > 0.25f -> hatY
                else -> 0f
            }
            engine.setGamepadConnected(true)
            engine.setJoystick(lx, ly)
            return true
        }
        return super.dispatchGenericMotionEvent(ev)
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (::engine.isInitialized && (event.source and InputDevice.SOURCE_GAMEPAD == InputDevice.SOURCE_GAMEPAD || event.source and InputDevice.SOURCE_JOYSTICK == InputDevice.SOURCE_JOYSTICK)) {
            if (event.action == KeyEvent.ACTION_DOWN && event.repeatCount == 0) {
                engine.setGamepadConnected(true)
                val handled = when (event.keyCode) {
                    KeyEvent.KEYCODE_BUTTON_A -> { engine.triggerAttack(); true }
                    KeyEvent.KEYCODE_BUTTON_B -> { engine.triggerDash(); true }
                    KeyEvent.KEYCODE_BUTTON_X -> { engine.triggerParry(); true }
                    KeyEvent.KEYCODE_BUTTON_Y -> { engine.triggerInteract(); true }
                    KeyEvent.KEYCODE_BUTTON_L1 -> { engine.triggerSkill(1); true }
                    KeyEvent.KEYCODE_BUTTON_R1 -> { engine.triggerSkill(2); true }
                    KeyEvent.KEYCODE_BUTTON_L2 -> { engine.triggerSkill(3); true }
                    KeyEvent.KEYCODE_BUTTON_R2 -> { engine.triggerSkill(4); true }
                    KeyEvent.KEYCODE_BUTTON_THUMBL -> { engine.usePotion(); true }
                    KeyEvent.KEYCODE_BUTTON_THUMBR -> { engine.cycleTarget(); true }
                    KeyEvent.KEYCODE_BUTTON_START -> {
                        val cur = engine.hudState.value.activeModal
                        if (cur == ModalType.SETTINGS) engine.closeModal() else engine.openModal(ModalType.SETTINGS)
                        true
                    }
                    KeyEvent.KEYCODE_BUTTON_SELECT -> {
                        val cur = engine.hudState.value.activeModal
                        if (cur == ModalType.REGIONS) engine.closeModal() else engine.openModal(ModalType.REGIONS)
                        true
                    }
                    else -> false
                }
                if (handled) return true
            }
        }
        return super.dispatchKeyEvent(event)
    }

    private fun applyWindowPrefs(mode: OrientationMode, fullscreen: Boolean) {
        runCatching {
            requestedOrientation = when (mode) {
                OrientationMode.AUTO -> ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                OrientationMode.LANDSCAPE -> ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                OrientationMode.PORTRAIT -> ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
            }
        }
        runCatching {
            val controller = WindowCompat.getInsetsController(window, window.decorView)
            controller.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            if (fullscreen) {
                controller.hide(WindowInsetsCompat.Type.systemBars())
            } else {
                controller.show(WindowInsetsCompat.Type.systemBars())
            }
        }
    }
}
