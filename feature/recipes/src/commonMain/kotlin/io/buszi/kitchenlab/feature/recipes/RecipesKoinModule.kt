package io.buszi.kitchenlab.feature.recipes

import io.buszi.kitchenlab.core.database.DatabaseKoinModule
import org.koin.core.annotation.ComponentScan
import org.koin.core.annotation.Module

@Module(includes = [DatabaseKoinModule::class])
@ComponentScan("io.buszi.kitchenlab.feature.recipes")
class RecipesKoinModule
