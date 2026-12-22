package io.buszi.kitchenlab.feature.home

import io.buszi.kitchenlab.core.database.DatabaseKoinModule
import io.buszi.kitchenlab.core.model.ModelKoinModule
import org.koin.core.annotation.ComponentScan
import org.koin.core.annotation.Module

@Module(includes = [ModelKoinModule::class, DatabaseKoinModule::class])
@ComponentScan("io.buszi.kitchenlab.feature.home")
class HomeKoinModule
