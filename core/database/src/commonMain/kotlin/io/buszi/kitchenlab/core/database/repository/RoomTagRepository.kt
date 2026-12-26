package io.buszi.kitchenlab.core.database.repository

import io.buszi.kitchenlab.core.database.dao.TagDao
import io.buszi.kitchenlab.core.database.entity.TagEntity
import io.buszi.kitchenlab.core.database.sync.SyncKind
import io.buszi.kitchenlab.core.database.trash.TrashBin
import io.buszi.kitchenlab.core.model.text.withoutCaseAndDiacritics
import io.buszi.kitchenlab.core.recipe.model.BuiltInTag
import kotlin.time.Clock
import kotlin.uuid.Uuid
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.koin.core.annotation.Single

@Single(binds = [TagRepository::class])
internal class RoomTagRepository(
    private val dao: TagDao,
    private val trash: TrashBin,
    private val clock: Clock,
) : TagRepository {

    /** Between looking for a name and saving it, nothing else may add it. */
    private val namesLock = Mutex()

    override fun observeTags(): Flow<List<RecipeTag>> = dao.observeTags().map { it.toRecipeTags() }

    override suspend fun addTag(name: String, builtInNames: Map<BuiltInTag, String>): RecipeTag = namesLock.withLock {
        val cleaned = name.cleaned()
        findTag(cleaned, builtInNames) ?: RecipeTag.Own(Uuid.random().toString(), cleaned).also {
            dao.insertTag(TagEntity(it.id, builtInKey = null, it.name, tagGroup = null, clock.now().toEpochMilliseconds()))
        }
    }

    override suspend fun renameTag(tagId: String, name: String, builtInNames: Map<BuiltInTag, String>): Boolean = namesLock.withLock {
        val cleaned = name.cleaned()
        val isFree = findTag(cleaned, builtInNames).let { it == null || it.id == tagId }
        if (isFree) dao.renameOwnTag(tagId, cleaned)
        isFree
    }

    override suspend fun deleteTag(tagId: String) = trash.move(SyncKind.TAG, tagId)

    override suspend fun setRecipes(tagId: String, recipeIds: Set<String>) = dao.setRecipes(tagId, recipeIds)

    private suspend fun findTag(name: String, builtInNames: Map<BuiltInTag, String>): RecipeTag? {
        val searched = name.withoutCaseAndDiacritics()
        val builtIn = builtInNames.entries.find { (_, builtInName) -> builtInName.withoutCaseAndDiacritics() == searched }
        return builtIn?.let { RecipeTag.BuiltIn(it.key) }
            ?: dao.ownTags().toRecipeTags().filterIsInstance<RecipeTag.Own>().find { it.name.withoutCaseAndDiacritics() == searched }
    }

    private fun String.cleaned(): String =
        trim().replace(Regex("\\s+"), " ").also { require(it.isNotEmpty()) { "A tag needs a name" } }
}
