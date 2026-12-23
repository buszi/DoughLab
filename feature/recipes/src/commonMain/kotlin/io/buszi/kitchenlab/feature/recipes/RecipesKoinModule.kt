package io.buszi.kitchenlab.feature.recipes

import io.buszi.kitchenlab.core.ai.AiKoinModule
import io.buszi.kitchenlab.core.database.DatabaseKoinModule
import org.koin.core.annotation.ComponentScan
import org.koin.core.annotation.Module

@Module(includes = [AiKoinModule::class, DatabaseKoinModule::class])
@ComponentScan("io.buszi.kitchenlab.feature.recipes")
class RecipesKoinModule
