package io.buszi.kitchenlab.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.buszi.kitchenlab.core.model.time.TimeCalculator
import io.buszi.kitchenlab.core.model.update.AppUpdate
import io.buszi.kitchenlab.core.model.update.AppUpdater
import io.buszi.kitchenlab.core.sync.SyncManager
import io.buszi.kitchenlab.core.sync.SyncState
import io.buszi.kitchenlab.core.ui.home.HomeItemUi
import io.buszi.kitchenlab.feature.home.model.CurrentItemUi
import io.buszi.kitchenlab.feature.home.model.HomeDayUi
import io.buszi.kitchenlab.feature.home.model.HomeUiState
import io.buszi.kitchenlab.feature.home.model.RelativeDay
import kotlin.math.ceil
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import org.koin.android.annotation.KoinViewModel
import org.koin.core.annotation.Provided

@OptIn(ExperimentalCoroutinesApi::class)
@KoinViewModel
class HomeViewModel(
    private val sources: HomeItemSources,
    private val timeCalculator: TimeCalculator,
    @Provided private val appUpdater: AppUpdater,
    syncManager: SyncManager,
) : ViewModel() {

    /** How many times the texts were asked for. Each time, the items are read again in the language used then. */
    private val textLoads = MutableStateFlow(0)

    val uiState: StateFlow<HomeUiState> = combine(
        textLoads.filter { it > 0 }.flatMapLatest { sources.observeItems() },
        timeCalculator.everyMinute(),
        appUpdater.availableUpdate,
        syncManager.state,
        ::createState,
    ).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())

    /** Call on start and whenever the app's language changes. */
    fun loadTexts() = textLoads.update { it + 1 }

    fun onUpdateClick() = appUpdater.install()

    private fun createState(items: List<HomeItemUi>, now: Instant, update: AppUpdate?, sync: SyncState): HomeUiState {
        val (past, open) = items.partition { it.at.isOverBy(now) }
        val (current, later) = open.partition { it.isTimerRunning || it.startsAt <= now }
        return HomeUiState(
            isLoading = false,
            now = now,
            current = current.map { it.toCurrent(now) }.sortedWith(compareBy({ !it.item.isTimerRunning }, { it.next?.startAt ?: it.item.at })),
            comingUp = later.sortedBy { it.startsAt }.groupBy { timeCalculator.toLocal(it.startsAt).date }.values.map { it.toDay(now) },
            past = past.sortedByDescending { it.at },
            toBuyCount = open.sumOf { it.ingredientCount - it.checkedCount },
            appUpdate = update,
            syncFailedSince = if (sync.isOverdue(now)) sync.lastSyncedAt ?: sync.connectedAt else null,
        )
    }

    private fun HomeItemUi.toCurrent(now: Instant): CurrentItemUi {
        val next = steps.find { it.startAt > now }
        return CurrentItemUi(
            item = this,
            step = steps.findLast { it.startAt <= now },
            next = next,
            remainingMinutes = next?.let { ceil((it.startAt - now) / 1.minutes).toInt() },
        )
    }

    /** All of them start on the same day. */
    private fun List<HomeItemUi>.toDay(now: Instant): HomeDayUi {
        val date = first().startsAt
        val day = when (timeCalculator.toLocal(date).date) {
            timeCalculator.toLocal(now).date -> RelativeDay.TODAY
            timeCalculator.toLocal(timeCalculator.plusDays(now, 1)).date -> RelativeDay.TOMORROW
            else -> RelativeDay.LATER
        }
        return HomeDayUi(day, date, this)
    }
}
