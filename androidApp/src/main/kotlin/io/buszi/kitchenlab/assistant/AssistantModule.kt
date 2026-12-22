package io.buszi.kitchenlab.assistant

import io.buszi.kitchenlab.core.ai.assistant.CulinaryAssistant
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.bind
import org.koin.dsl.module

val assistantModule = module {
    single { GeminiNanoAssistant(androidContext(), describePlan = get(), timeCalculator = get()) } bind CulinaryAssistant::class
}
