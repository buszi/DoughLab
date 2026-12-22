package io.buszi.doughlab

import android.app.Application
import io.buszi.doughlab.assistant.assistantModule
import io.buszi.doughlab.di.AppKoinModule
import io.buszi.doughlab.session.AndroidFermentationSessionTracker
import io.buszi.doughlab.session.sessionModule
import io.buszi.doughlab.update.updateModule
import org.koin.android.ext.android.get
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import org.koin.ksp.generated.module

class DoughLabApplication : Application() {
    override fun onCreate() {
        super.onCreate()

        startKoin {
            androidLogger()
            androidContext(this@DoughLabApplication)
            modules(AppKoinModule().module, sessionModule, updateModule, assistantModule)
        }
        // Android removes the notification when it force-stops the app.
        get<AndroidFermentationSessionTracker>().refresh()
    }
}
