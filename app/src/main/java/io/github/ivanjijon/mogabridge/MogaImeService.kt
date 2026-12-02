package io.github.ivanjijon.mogabridge

import android.content.Intent
import android.graphics.Color
import android.inputmethodservice.InputMethodService
import android.util.Log
import android.util.TypedValue
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.LinearLayout
import android.widget.TextView
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * Unrooted OS input path: when this IME is selected into a focused field,
 * MOGA button edges become [KeyEvent]s via [InputConnection.sendKeyEvent].
 */
class MogaImeService : InputMethodService() {

    companion object {
        private const val TAG = "MogaBridge"
    }

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var collectJob: Job? = null
    private var lastPressed: Map<MogaKeyMap.Line, Boolean> = emptyMap()

    override fun onCreate() {
        super.onCreate()
        Log.i(TAG, "IME onCreate")
        startCollecting()
    }

    override fun onDestroy() {
        collectJob?.cancel()
        serviceScope.cancel()
        super.onDestroy()
        Log.i(TAG, "IME onDestroy")
    }

    override fun onCreateInputView(): View {
        val pad = TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            16f,
            resources.displayMetrics
        ).toInt()

        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#1A1A1A"))
            setPadding(pad, pad, pad, pad)
            gravity = Gravity.CENTER_HORIZONTAL

            addView(
                TextView(context).apply {
                    text = appString("ime_panel_title") ?: "MogaBridge"
                    setTextColor(Color.WHITE)
                    setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f)
                    paint.isFakeBoldText = true
                    gravity = Gravity.CENTER
                }
            )

            addView(
                TextView(context).apply {
                    text = appString("ime_panel_hint")
                        ?: "Left stick = WASD, right = IJKL, face = ZXCV.\nKeep MogaBridge connected in Game mode."
                    setTextColor(Color.parseColor("#B0B0B0"))
                    setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
                    gravity = Gravity.CENTER
                    setPadding(0, pad / 4, 0, 0)
                }
            )

            addView(
                TextView(context).apply {
                    text = appString("ime_open_app") ?: "Open MogaBridge"
                    setTextColor(Color.parseColor("#90CAF9"))
                    setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
                    setPadding(pad / 2, pad * 3 / 4, pad / 2, pad / 2)
                    isClickable = true
                    isFocusable = true
                    setOnClickListener {
                        val launch = packageManager.getLaunchIntentForPackage(packageName)?.apply {
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                        if (launch != null) startActivity(launch)
                    }
                }
            )
        }
    }

    /** Resolve `@string/name` without a compile-time app `R` reference (IDE-friendly). */
    private fun appString(name: String): String? {
        val id = resources.getIdentifier(name, "string", packageName)
        return if (id != 0) getString(id) else null
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        startCollecting()
    }

    override fun onEvaluateFullscreenMode(): Boolean = false

    private fun startCollecting() {
        if (collectJob?.isActive == true) return
        val app = application
        if (app !is MogaBridgeApp) {
            Log.w(TAG, "IME: Application is not MogaBridgeApp")
            return
        }
        collectJob = serviceScope.launch {
            app.link.uiState.collect { ui ->
                dispatchEdges(ui.controller)
            }
        }
    }

    private fun dispatchEdges(state: MogaState) {
        val now = MogaKeyMap.pressed(state)
        val profile = ImeProfileStore.profile.value
        val connection = currentInputConnection ?: run {
            lastPressed = now
            return
        }
        for (line in MogaKeyMap.Line.entries) {
            val down = now[line] == true
            val was = lastPressed[line] == true
            if (down == was) continue
            val keyCode = profile.keyCode(line)
            val action = if (down) KeyEvent.ACTION_DOWN else KeyEvent.ACTION_UP
            val t = System.currentTimeMillis()
            connection.sendKeyEvent(KeyEvent(t, t, action, keyCode, 0))
            Log.d(
                TAG,
                "IME key ${line.name} ${if (down) "DOWN" else "UP"} " +
                        "code=$keyCode profile=${profile.name}"
            )
        }
        lastPressed = now
    }
}
