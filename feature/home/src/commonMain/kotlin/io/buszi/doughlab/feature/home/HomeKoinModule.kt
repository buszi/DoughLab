package io.buszi.doughlab.feature.home

import io.buszi.doughlab.core.database.DatabaseKoinModule
import io.buszi.doughlab.core.model.ModelKoinModule
import org.koin.core.annotation.ComponentScan
import org.koin.core.annotation.Module

@Module(includes = [ModelKoinModule::class, DatabaseKoinModule::class])
@ComponentScan("io.buszi.doughlab.feature.home")
class HomeKoinModule
