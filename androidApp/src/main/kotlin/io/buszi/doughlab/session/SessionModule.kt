package io.buszi.doughlab.session

import io.buszi.doughlab.core.model.session.FermentationSessionTracker
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.bind
import org.koin.dsl.module

val sessionModule = module {
    single {
        AndroidFermentationSessionTracker(
            store = SessionStore(androidContext()),
            notifier = SessionNotifier(androidContext(), plannerRegistry = get()),
            alarm = SessionAlarm(androidContext()),
            timeCalculator = get(),
        )
    } bind FermentationSessionTracker::class
}
