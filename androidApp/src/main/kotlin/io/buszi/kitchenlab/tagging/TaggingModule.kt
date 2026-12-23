package io.buszi.kitchenlab.tagging

import io.buszi.kitchenlab.core.ai.tagging.TagJudge
import org.koin.dsl.bind
import org.koin.dsl.module

val taggingModule = module {
    single { GeminiNanoTagJudge() } bind TagJudge::class
}
