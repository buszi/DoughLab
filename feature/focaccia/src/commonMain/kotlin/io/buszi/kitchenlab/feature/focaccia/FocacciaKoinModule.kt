package io.buszi.kitchenlab.feature.focaccia

import io.buszi.kitchenlab.core.database.DatabaseKoinModule
import io.buszi.kitchenlab.core.model.ModelKoinModule
import io.buszi.kitchenlab.core.planner.PlannerKoinModule
import org.koin.core.annotation.ComponentScan
import org.koin.core.annotation.Module

@Module(includes = [ModelKoinModule::class, DatabaseKoinModule::class, PlannerKoinModule::class])
@ComponentScan("io.buszi.kitchenlab.feature.focaccia")
class FocacciaKoinModule
