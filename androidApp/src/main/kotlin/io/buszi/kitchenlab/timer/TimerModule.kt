package io.buszi.kitchenlab.timer

import io.buszi.kitchenlab.core.model.timer.KitchenTimerTracker
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.bind
import org.koin.dsl.module

val timerModule = module {
    single { KitchenTimerNotifier(androidContext()) }
    single {
        AndroidKitchenTimerTracker(
            store = KitchenTimerStore(androidContext()),
            notifier = get(),
            alarm = KitchenTimerAlarm(androidContext()),
            timeCalculator = get(),
        )
    } bind KitchenTimerTracker::class
}
