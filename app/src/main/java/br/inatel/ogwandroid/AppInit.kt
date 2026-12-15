package br.inatel.ogwandroid

import android.app.Application
import android.util.Log
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import br.inatel.ogwandroid.services.configuration.ConfigurationAppManager
import br.inatel.ogwandroid.services.configuration.ConfigurationType
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import javax.inject.Inject

private const val TAG = "AppInit"

@HiltAndroidApp
class AppInit: Application(), Configuration.Provider {
    @Inject
    lateinit var configurationAppManager: ConfigurationAppManager
    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .setMinimumLoggingLevel(Log.ASSERT)
            .build()

    override fun onCreate() {
        super.onCreate()

        runBlocking {
            withContext(Dispatchers.IO) {
                configurationAppManager.initializeApp(ConfigurationType.AppStartup)
            }
        }
    }
}