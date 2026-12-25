package io.buszi.kitchenlab.di

import io.buszi.kitchenlab.core.ai.AiKoinModule
import io.buszi.kitchenlab.core.database.DatabaseKoinModule
import io.buszi.kitchenlab.core.model.ModelKoinModule
import io.buszi.kitchenlab.core.planner.PlannerKoinModule
import io.buszi.kitchenlab.core.sync.SyncKoinModule
import io.buszi.kitchenlab.feature.focaccia.FocacciaKoinModule
import io.buszi.kitchenlab.feature.dough.DoughKoinModule
import io.buszi.kitchenlab.feature.home.HomeKoinModule
import io.buszi.kitchenlab.feature.pizza.PizzaKoinModule
import io.buszi.kitchenlab.feature.recipes.RecipesKoinModule
import io.buszi.kitchenlab.feature.settings.SettingsKoinModule
import org.koin.core.annotation.Module

/** Root module. Every `:core:*` and `:feature:*` Koin module is included here. */
@Module(
    includes = [
        ModelKoinModule::class,
        DatabaseKoinModule::class,
        AiKoinModule::class,
        HomeKoinModule::class,
        DoughKoinModule::class,
        PizzaKoinModule::class,
        FocacciaKoinModule::class,
        RecipesKoinModule::class,
        SettingsKoinModule::class,
        PlannerKoinModule::class,
        SyncKoinModule::class,
    ],
)
class AppKoinModule
