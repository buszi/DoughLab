package io.buszi.kitchenlab.feature.settings

import io.buszi.kitchenlab.core.sync.SyncKoinModule
import org.koin.core.annotation.ComponentScan
import org.koin.core.annotation.Module

@Module(includes = [SyncKoinModule::class])
@ComponentScan("io.buszi.kitchenlab.feature.settings")
class SettingsKoinModule
