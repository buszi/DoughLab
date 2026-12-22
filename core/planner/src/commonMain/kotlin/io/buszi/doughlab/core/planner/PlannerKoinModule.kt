package io.buszi.doughlab.core.planner

import io.buszi.doughlab.core.ai.AiKoinModule
import io.buszi.doughlab.core.database.DatabaseKoinModule
import io.buszi.doughlab.core.model.ModelKoinModule
import org.koin.core.annotation.ComponentScan
import org.koin.core.annotation.Module

/** The screens all dough planners share: a saved plan and its assistant. */
@Module(includes = [ModelKoinModule::class, DatabaseKoinModule::class, AiKoinModule::class])
@ComponentScan("io.buszi.doughlab.core.planner")
class PlannerKoinModule
