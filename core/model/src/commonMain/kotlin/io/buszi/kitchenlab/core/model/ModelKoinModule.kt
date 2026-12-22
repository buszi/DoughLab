package io.buszi.kitchenlab.core.model

import org.koin.core.annotation.ComponentScan
import org.koin.core.annotation.Module
import org.koin.core.annotation.Single
import kotlin.time.Clock

@Module
@ComponentScan("io.buszi.kitchenlab.core.model")
class ModelKoinModule {
    @Single
    fun clock(): Clock = Clock.System
}
