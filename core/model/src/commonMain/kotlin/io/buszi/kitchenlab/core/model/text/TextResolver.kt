package io.buszi.kitchenlab.core.model.text

import org.jetbrains.compose.resources.StringResource

/** Reads localized strings outside of Compose, so that search can match them. */
interface TextResolver {
    suspend fun resolve(resource: StringResource): String
}
