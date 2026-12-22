package io.buszi.kitchenlab.core.planner

import io.buszi.kitchenlab.core.ai.AiKoinModule
import io.buszi.kitchenlab.core.database.DatabaseKoinModule
import io.buszi.kitchenlab.core.model.ModelKoinModule
import org.koin.core.annotation.ComponentScan
import org.koin.core.annotation.Module

/** The screens all dough planners share: a saved plan and its assistant. */
@Module(includes = [ModelKoinModule::class, DatabaseKoinModule::class, AiKoinModule::class])
@ComponentScan("io.buszi.kitchenlab.core.planner")
class PlannerKoinModule
