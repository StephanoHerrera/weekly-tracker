package com.helus.weeklytracker.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.helus.weeklytracker.data.ScheduleRepository
import com.helus.weeklytracker.domain.Conflict
import com.helus.weeklytracker.domain.ConflictEngine
import com.helus.weeklytracker.domain.CategoryOption
import com.helus.weeklytracker.domain.ScheduleBlock
import com.helus.weeklytracker.domain.ScheduledBlockStatus
import com.helus.weeklytracker.domain.ReplanningEngine
import com.helus.weeklytracker.domain.ReplanningProposal
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.TemporalAdjusters
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class ScheduleViewModel(
    private val repository: ScheduleRepository,
    private val zoneId: ZoneId = ZoneId.systemDefault(),
    private val conflictEngine: ConflictEngine = ConflictEngine(),
    private val replanningEngine: ReplanningEngine = ReplanningEngine(),
) : ViewModel() {
    private val today = LocalDate.now(zoneId)
    private val todayStart = today.atStartOfDay(zoneId).toInstant()
    private val tomorrowStart = today.plusDays(1).atStartOfDay(zoneId).toInstant()

    val todayBlocks: StateFlow<List<ScheduleBlock>> = repository
        .observeBetween(todayStart, tomorrowStart)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val todayConflicts: StateFlow<List<Conflict>> = todayBlocks
        .map(conflictEngine::detect)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val categories: StateFlow<List<CategoryOption>> = repository.observeCategories()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _weekStart = MutableStateFlow(
        today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)),
    )
    val weekStart: StateFlow<LocalDate> = _weekStart

    val weekBlocks: StateFlow<List<ScheduleBlock>> = _weekStart
        .flatMapLatest { start ->
            repository.observeBetween(
                start.atStartOfDay(zoneId).toInstant(),
                start.plusDays(7).atStartOfDay(zoneId).toInstant(),
            )
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val weekConflicts: StateFlow<List<Conflict>> = weekBlocks
        .map(conflictEngine::detect)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _selectedBlock = MutableStateFlow<ScheduleBlock?>(null)
    val selectedBlock: StateFlow<ScheduleBlock?> = _selectedBlock

    private val _replanningProposal = MutableStateFlow<ReplanningProposal?>(null)
    val replanningProposal: StateFlow<ReplanningProposal?> = _replanningProposal

    fun previousWeek() {
        _weekStart.value = _weekStart.value.minusWeeks(1)
    }

    fun nextWeek() {
        _weekStart.value = _weekStart.value.plusWeeks(1)
    }

    fun currentWeek() {
        _weekStart.value = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    }

    fun loadBlock(id: Long) {
        viewModelScope.launch { _selectedBlock.value = repository.getBlock(id) }
    }

    fun loadNewBlock(epochDay: Long) {
        viewModelScope.launch { _selectedBlock.value = repository.newDraft(LocalDate.ofEpochDay(epochDay), zoneId) }
    }

    fun clearSelectedBlock() {
        _selectedBlock.value = null
    }

    fun saveBlock(block: ScheduleBlock, entireRoutine: Boolean, onSaved: () -> Unit) {
        viewModelScope.launch {
            when {
                block.id == 0L -> repository.createOccurrence(block)
                entireRoutine -> repository.updateEntireRoutine(block)
                else -> repository.updateOccurrence(block)
            }
            _selectedBlock.value = null
            onSaved()
        }
    }

    fun setStatus(id: Long, status: ScheduledBlockStatus) {
        viewModelScope.launch { repository.setStatus(id, status) }
    }

    fun startNow(id: Long) {
        viewModelScope.launch {
            val block = repository.getBlock(id) ?: return@launch
            val now = Instant.now()
            if (now < block.end) {
                repository.updateOccurrence(block.copy(start = now, status = ScheduledBlockStatus.ACTIVE))
            }
        }
    }

    fun endNow(id: Long) {
        viewModelScope.launch {
            val block = repository.getBlock(id) ?: return@launch
            val now = Instant.now()
            repository.updateOccurrence(
                block.copy(
                    end = maxOf(now, block.start.plusSeconds(60)),
                    status = ScheduledBlockStatus.COMPLETED,
                ),
            )
        }
    }

    fun cancelBlock(id: Long, onCancelled: () -> Unit) {
        viewModelScope.launch {
            repository.setStatus(id, ScheduledBlockStatus.CANCELLED)
            _selectedBlock.value = null
            onCancelled()
        }
    }

    fun proposeWorkFinishesLate(minutes: Long = 60) {
        val work = todayBlocks.value.firstOrNull { it.categoryName == "Work" }
        _replanningProposal.value = if (work == null) {
            ReplanningProposal("Work finishes late", emptyList(), emptyList(), false, listOf("No work block is scheduled today."))
        } else {
            replanningEngine.proposeDelay(todayBlocks.value, work.id, minutes)
        }
    }

    fun dismissReplanning() {
        _replanningProposal.value = null
    }

    fun acceptReplanning(onAccepted: () -> Unit) {
        val proposal = _replanningProposal.value ?: return
        if (!proposal.canApply) return
        viewModelScope.launch {
            repository.applyReplanning(proposal.changes.map { it.after })
            _replanningProposal.value = null
            onAccepted()
        }
    }

    companion object {
        fun factory(repository: ScheduleRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    ScheduleViewModel(repository) as T
            }
    }
}
