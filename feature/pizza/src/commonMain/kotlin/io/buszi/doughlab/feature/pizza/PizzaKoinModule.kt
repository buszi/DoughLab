package io.buszi.doughlab.feature.pizza

import io.buszi.doughlab.core.database.DatabaseKoinModule
import io.buszi.doughlab.core.model.ModelKoinModule
import io.buszi.doughlab.core.planner.PlannerKoinModule
import org.koin.core.annotation.ComponentScan
import org.koin.core.annotation.Module

@Module(includes = [ModelKoinModule::class, DatabaseKoinModule::class, PlannerKoinModule::class])
@ComponentScan("io.buszi.doughlab.feature.pizza")
class PizzaKoinModule
