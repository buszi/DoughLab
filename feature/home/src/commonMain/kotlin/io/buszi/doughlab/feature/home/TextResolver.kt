package io.buszi.doughlab.feature.home

import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.koin.core.annotation.Single

/** Reads localized strings outside of Compose, so that search can match them. */
interface TextResolver {
    suspend fun resolve(resource: StringResource): String
}

@Single(binds = [TextResolver::class])
internal class ResourceTextResolver : TextResolver {
    override suspend fun resolve(resource: StringResource): String = getString(resource)
}
