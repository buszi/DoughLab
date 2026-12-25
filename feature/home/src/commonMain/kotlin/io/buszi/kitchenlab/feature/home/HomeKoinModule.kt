package io.buszi.kitchenlab.feature.home

import io.buszi.kitchenlab.core.model.ModelKoinModule
import io.buszi.kitchenlab.core.sync.SyncKoinModule
import org.koin.core.annotation.ComponentScan
import org.koin.core.annotation.Module

@Module(includes = [ModelKoinModule::class, SyncKoinModule::class])
@ComponentScan("io.buszi.kitchenlab.feature.home")
class HomeKoinModule
