package io.buszi.doughlab.feature.recipes

import io.buszi.doughlab.core.database.DatabaseKoinModule
import org.koin.core.annotation.ComponentScan
import org.koin.core.annotation.Module

@Module(includes = [DatabaseKoinModule::class])
@ComponentScan("io.buszi.doughlab.feature.recipes")
class RecipesKoinModule
