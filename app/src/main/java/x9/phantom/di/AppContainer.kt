package x9.phantom.di

import android.content.Context
import x9.phantom.audio.SynthSoundPlayer
import x9.phantom.data.local.X9Database
import x9.phantom.data.repository.HistoryRepository
import x9.phantom.data.repository.SettingsRepository

class AppContainer(context: Context) {
    private val appContext = context.applicationContext
    private val database: X9Database by lazy { X9Database.getInstance(appContext) }

    val historyRepository: HistoryRepository by lazy {
        HistoryRepository(database.calculationDao())
    }

    val settingsRepository: SettingsRepository by lazy {
        SettingsRepository(appContext)
    }

    val soundPlayer: SynthSoundPlayer by lazy {
        SynthSoundPlayer()
    }
}
