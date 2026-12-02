package io.github.ivanjijon.mogabridge

import android.content.Context
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Persists and publishes the active [ImeProfile] for UI + IME. */
object ImeProfileStore {
    private const val TAG = "MogaBridge"
    private const val PREFS = "mogabridge"
    private const val KEY = "ime_profile"
    /** Bumps when the factory default changes so old LETTERS installs pick up Nintendo. */
    private const val KEY_DEFAULT_GEN = "ime_profile_default_gen"
    private const val DEFAULT_GEN = 2

    private val _profile = MutableStateFlow(ImeProfile.NINTENDO)
    val profile: StateFlow<ImeProfile> = _profile.asStateFlow()

    @Volatile
    private var initialized = false

    fun init(context: Context) {
        if (initialized) return
        val prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val gen = prefs.getInt(KEY_DEFAULT_GEN, 1)
        var saved = prefs.getString(KEY, null)
        // Gen 2: factory default is Nintendo (was Letters). Replace only the old default.
        if (gen < DEFAULT_GEN && (saved == null || saved == ImeProfile.LETTERS.name)) {
            saved = ImeProfile.NINTENDO.name
            prefs.edit()
                .putString(KEY, saved)
                .putInt(KEY_DEFAULT_GEN, DEFAULT_GEN)
                .apply()
        } else if (gen < DEFAULT_GEN) {
            prefs.edit().putInt(KEY_DEFAULT_GEN, DEFAULT_GEN).apply()
        }
        _profile.value =
            ImeProfile.entries.find { it.name == saved } ?: ImeProfile.NINTENDO
        initialized = true
        Log.i(TAG, "IME profile loaded: ${_profile.value.name}")
    }

    fun set(context: Context, profile: ImeProfile) {
        init(context)
        if (_profile.value == profile) return
        _profile.value = profile
        context.applicationContext
            .getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY, profile.name)
            .apply()
        Log.i(TAG, "IME profile selected: ${profile.name}")
    }
}
