package io.buszi.kitchenlab.feature.settings.sync.component

import androidx.compose.runtime.Composable
import io.buszi.kitchenlab.core.sync.SyncFailure
import io.buszi.kitchenlab.core.ui.format.rememberDateFormat
import io.buszi.kitchenlab.feature.settings.resources.Res
import io.buszi.kitchenlab.feature.settings.resources.sync_error_answer
import io.buszi.kitchenlab.feature.settings.resources.sync_error_certificate
import io.buszi.kitchenlab.feature.settings.resources.sync_error_key
import io.buszi.kitchenlab.feature.settings.resources.sync_error_unreachable
import io.buszi.kitchenlab.feature.settings.resources.sync_last
import io.buszi.kitchenlab.feature.settings.resources.sync_never
import kotlin.time.Instant
import org.jetbrains.compose.resources.stringResource

/** What is wrong and what to do about it. */
@Composable
internal fun failureText(failure: SyncFailure): String = stringResource(
    when (failure) {
        SyncFailure.UNREACHABLE -> Res.string.sync_error_unreachable
        SyncFailure.CERTIFICATE -> Res.string.sync_error_certificate
        SyncFailure.WRONG_KEY -> Res.string.sync_error_key
        SyncFailure.UNEXPECTED_ANSWER -> Res.string.sync_error_answer
    },
)

@Composable
internal fun lastSyncedText(lastSyncedAt: Instant?): String {
    val dates = rememberDateFormat()
    if (lastSyncedAt == null) return stringResource(Res.string.sync_never)
    return stringResource(Res.string.sync_last, dates.day(lastSyncedAt), dates.time(lastSyncedAt))
}
