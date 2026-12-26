package io.buszi.kitchenlab.feature.settings.sync.component

import androidx.compose.runtime.Composable
import io.buszi.kitchenlab.core.sync.SyncFailure
import io.buszi.kitchenlab.core.ui.format.rememberDateFormat
import io.buszi.kitchenlab.feature.settings.resources.Res
import io.buszi.kitchenlab.feature.settings.resources.sync_error_answer
import io.buszi.kitchenlab.feature.settings.resources.sync_error_certificate
import io.buszi.kitchenlab.feature.settings.resources.sync_error_key
import io.buszi.kitchenlab.feature.settings.resources.sync_error_old
import io.buszi.kitchenlab.feature.settings.resources.sync_error_unreachable
import io.buszi.kitchenlab.feature.settings.resources.sync_last
import io.buszi.kitchenlab.feature.settings.resources.sync_last_copy
import io.buszi.kitchenlab.feature.settings.resources.sync_never
import io.buszi.kitchenlab.feature.settings.resources.sync_no_copy
import kotlin.time.Instant
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.stringResource

/** What is wrong and what to do about it. */
@Composable
internal fun failureText(failure: SyncFailure): String = stringResource(
    when (failure) {
        SyncFailure.UNREACHABLE -> Res.string.sync_error_unreachable
        SyncFailure.CERTIFICATE -> Res.string.sync_error_certificate
        SyncFailure.WRONG_KEY -> Res.string.sync_error_key
        SyncFailure.UNEXPECTED_ANSWER -> Res.string.sync_error_answer
        SyncFailure.SERVER_TOO_OLD -> Res.string.sync_error_old
    },
)

/** When the server made its last encrypted copy. */
@Composable
internal fun lastCopyText(lastCopyDate: LocalDate?): String {
    val dates = rememberDateFormat()
    return if (lastCopyDate == null) stringResource(Res.string.sync_no_copy) else stringResource(Res.string.sync_last_copy, dates.day(lastCopyDate))
}

@Composable
internal fun lastSyncedText(lastSyncedAt: Instant?): String {
    val dates = rememberDateFormat()
    if (lastSyncedAt == null) return stringResource(Res.string.sync_never)
    return stringResource(Res.string.sync_last, dates.day(lastSyncedAt), dates.time(lastSyncedAt))
}
