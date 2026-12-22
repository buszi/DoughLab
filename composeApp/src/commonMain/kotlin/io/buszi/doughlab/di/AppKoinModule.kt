package io.buszi.doughlab.di

import io.buszi.doughlab.core.ai.AiKoinModule
import io.buszi.doughlab.core.database.DatabaseKoinModule
import io.buszi.doughlab.core.model.ModelKoinModule
import io.buszi.doughlab.core.planner.PlannerKoinModule
import io.buszi.doughlab.feature.focaccia.FocacciaKoinModule
import io.buszi.doughlab.feature.home.HomeKoinModule
import io.buszi.doughlab.feature.pizza.PizzaKoinModule
import io.buszi.doughlab.feature.recipes.RecipesKoinModule
import org.koin.core.annotation.Module

/** Root module. Every `:core:*` and `:feature:*` Koin module is included here. */
@Module(
    includes = [
        ModelKoinModule::class,
        DatabaseKoinModule::class,
        AiKoinModule::class,
        HomeKoinModule::class,
        PizzaKoinModule::class,
        FocacciaKoinModule::class,
        RecipesKoinModule::class,
        PlannerKoinModule::class,
    ],
)
class AppKoinModule
