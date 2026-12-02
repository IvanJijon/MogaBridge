package io.github.ivanjijon.mogabridge

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.database.ContentObserver
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.util.Log
import android.view.inputmethod.InputMethodManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.core.content.ContextCompat
import io.github.ivanjijon.mogabridge.ui.MogaScreen
import io.github.ivanjijon.mogabridge.ui.theme.MogaBg
import io.github.ivanjijon.mogabridge.ui.theme.MogaBridgeTheme

/**
 * UI shell: permissions + Compose. Bluetooth / Mode A live in [MogaBridgeApp.link].
 */
class MainActivity : ComponentActivity() {

    private lateinit var link: MogaLink

    private var imeKeyboardEnabled by mutableStateOf(false)
    private var imeInputSelected by mutableStateOf(false)

    private val imeSettingsObserver = object : ContentObserver(Handler(Looper.getMainLooper())) {
        override fun onChange(selfChange: Boolean) {
            refreshImeSetupState()
        }
    }

    private val requestBluetoothPermissions =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { results ->
            val allGranted = results.values.all { it }
            if (allGranted) {
                link.start()
            } else {
                link.reportPermissionsDenied()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val barScrim = MogaBg.toArgb()
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(barScrim),
            navigationBarStyle = SystemBarStyle.dark(barScrim),
        )

        link = (application as MogaBridgeApp).link

        Log.i(
            "MogaBridge",
            "device: ${Build.MANUFACTURER} ${Build.MODEL} Android ${Build.VERSION.RELEASE} " +
                    "(SDK ${Build.VERSION.SDK_INT})"
        )

        checkAndRequestBluetoothPermissions()
        refreshImeSetupState()
        contentResolver.registerContentObserver(
            Settings.Secure.getUriFor(Settings.Secure.DEFAULT_INPUT_METHOD),
            false,
            imeSettingsObserver
        )
        contentResolver.registerContentObserver(
            Settings.Secure.getUriFor(Settings.Secure.ENABLED_INPUT_METHODS),
            false,
            imeSettingsObserver
        )

        setContent {
            val ui by link.uiState.collectAsState()
            val imeProfile by ImeProfileStore.profile.collectAsState()
            MogaBridgeTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    MogaScreen(
                        status = ui.statusText,
                        phase = ui.phase,
                        state = ui.controller,
                        onTryAgain = { link.userRequestedRetry() },
                        onEnableIme = {
                            startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
                        },
                        onSelectIme = {
                            val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
                            imm.showInputMethodPicker()
                            // Picker is a system dialog — often no onPause/onResume. Poll after dismiss.
                            scheduleImeSetupRefresh()
                        },
                        imeKeyboardEnabled = imeKeyboardEnabled,
                        imeInputSelected = imeInputSelected,
                        imeProfile = imeProfile,
                        onImeProfileSelected = { ImeProfileStore.set(this, it) },
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        link.registerReceiver()
    }

    override fun onResume() {
        super.onResume()
        refreshImeSetupState()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            refreshImeSetupState()
        }
    }

    override fun onDestroy() {
        contentResolver.unregisterContentObserver(imeSettingsObserver)
        super.onDestroy()
    }

    // Keep BT discovery receiver + Mode A session across pause so the IME can use them.
    // Do not unregister/close here.

    private fun scheduleImeSetupRefresh() {
        val view = window.decorView
        view.post { refreshImeSetupState() }
        view.postDelayed({ refreshImeSetupState() }, 400)
        view.postDelayed({ refreshImeSetupState() }, 1_200)
        view.postDelayed({ refreshImeSetupState() }, 2_500)
    }

    private fun refreshImeSetupState() {
        val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
        val ourMethods = imm.inputMethodList.filter { it.packageName == packageName }
        val ourEnabled = imm.enabledInputMethodList.filter { it.packageName == packageName }
        imeKeyboardEnabled = ourEnabled.isNotEmpty()

        val current = Settings.Secure.getString(
            contentResolver,
            Settings.Secure.DEFAULT_INPUT_METHOD
        ).orEmpty()
        val ourIds = (ourMethods + ourEnabled).map { it.id }.toSet()
        imeInputSelected = current.isNotEmpty() && (
                current in ourIds ||
                        ourIds.any { current.equals(it, ignoreCase = true) } ||
                        (current.contains(packageName) && current.contains("MogaIme", ignoreCase = true))
                )

        Log.d(
            "MogaBridge",
            "IME setup enabled=$imeKeyboardEnabled selected=$imeInputSelected " +
                    "current='$current' ourIds=$ourIds"
        )
    }

    private fun checkAndRequestBluetoothPermissions() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
            link.start()
            return
        }

        val permissionsToRequest = arrayOf(
            Manifest.permission.BLUETOOTH_CONNECT,
            Manifest.permission.BLUETOOTH_SCAN
        ).filter { permission ->
            ContextCompat.checkSelfPermission(this, permission) != PackageManager.PERMISSION_GRANTED
        }.toTypedArray()

        if (permissionsToRequest.isNotEmpty()) {
            requestBluetoothPermissions.launch(permissionsToRequest)
        } else {
            link.start()
        }
    }
}
