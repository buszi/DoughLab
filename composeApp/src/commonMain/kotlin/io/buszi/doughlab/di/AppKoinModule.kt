package io.buszi.doughlab.di

import io.buszi.doughlab.core.database.DatabaseKoinModule
import io.buszi.doughlab.core.model.ModelKoinModule
import org.koin.core.annotation.Module

/** Root module. Every `:core:*` and `:feature:*` Koin module is included here. */
@Module(includes = [ModelKoinModule::class, DatabaseKoinModule::class])
class AppKoinModule
