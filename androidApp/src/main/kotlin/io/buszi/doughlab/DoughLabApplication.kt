package io.buszi.doughlab

import android.app.Application
import io.buszi.doughlab.di.AppKoinModule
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
            modules(AppKoinModule().module)
        }
    }
}
