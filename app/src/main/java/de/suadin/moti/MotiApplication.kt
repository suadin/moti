package de.suadin.moti

import android.app.Application
import de.suadin.moti.data.MotiRepository
import de.suadin.moti.data.buildDatabase

/**
 * Hält die Datenbank und das Repository für App, Widget und Action-Callback.
 */
class MotiApplication : Application() {
    val repository: MotiRepository by lazy {
        val db = buildDatabase(this)
        MotiRepository(db.presetDao(), db.logDao(), db.realWeightDao())
    }
}
