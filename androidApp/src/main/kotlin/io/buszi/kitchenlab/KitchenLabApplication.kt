package io.buszi.kitchenlab

import android.app.Application
import io.buszi.kitchenlab.assistant.assistantModule
import io.buszi.kitchenlab.di.AppKoinModule
import io.buszi.kitchenlab.session.AndroidFermentationSessionTracker
import io.buszi.kitchenlab.session.sessionModule
import io.buszi.kitchenlab.tagging.taggingModule
import io.buszi.kitchenlab.timer.AndroidKitchenTimerTracker
import io.buszi.kitchenlab.timer.timerModule
import io.buszi.kitchenlab.update.updateModule
import org.koin.android.ext.android.get
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import org.koin.ksp.generated.module

class KitchenLabApplication : Application() {
    override fun onCreate() {
        super.onCreate()

        startKoin {
            androidLogger()
            androidContext(this@KitchenLabApplication)
            modules(AppKoinModule().module, sessionModule, timerModule, updateModule, assistantModule, taggingModule)
        }
        // Android removes the notifications and alarms when it force-stops the app.
        get<AndroidFermentationSessionTracker>().refresh()
        get<AndroidKitchenTimerTracker>().refresh()
    }
}
