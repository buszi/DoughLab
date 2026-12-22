package io.buszi.kitchenlab.core.model.text

import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.koin.core.annotation.Single

@Single(binds = [TextResolver::class])
internal class ResourceTextResolver : TextResolver {
    override suspend fun resolve(resource: StringResource): String = getString(resource)
}
