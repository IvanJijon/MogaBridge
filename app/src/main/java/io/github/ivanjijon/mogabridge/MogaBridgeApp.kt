package io.github.ivanjijon.mogabridge

import android.app.Application
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

/**
 * Process-wide [MogaLink] so the Activity UI and the IME share one Mode A session.
 */
class MogaBridgeApp : Application() {

    private val applicationScope =
        CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    lateinit var link: MogaLink
        private set

    override fun onCreate() {
        super.onCreate()
        ImeProfileStore.init(this)
        link = MogaLink(this, applicationScope)
    }
}
