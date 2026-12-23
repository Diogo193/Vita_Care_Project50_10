package pt.upca.vita_care_project5010.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import pt.upca.vita_care_project5010.data.model.ReminderStatus
import pt.upca.vita_care_project5010.data.model.UserMed
import pt.upca.vita_care_project5010.data.repository.MedRepository
import pt.upca.vita_care_project5010.data.repository.ResultWrapper
import pt.upca.vita_care_project5010.data.repository.SettingsRepository
import pt.upca.vita_care_project5010.formatTime
import java.util.Calendar
import javax.inject.Inject

data class NextMedItem(
    val id: String,
    val name: String,
    val dose: String,
    val time: String,
    val hour: Int,
    val minute: Int
)

data class HomeViewState(
    val userName: String = "Utente",
    val nextMed: NextMedItem? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val medRepository: MedRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeViewState())
    val uiState: StateFlow<HomeViewState> = _uiState.asStateFlow()

    private var fetchSettingsJob: Job? = null
    private var fetchMedsJob: Job? = null

    init {
        viewModelScope.launch {
            medRepository.seedIfNeeded()
        }
        fetchHomeData()
    }

    fun fetchHomeData() {
        fetchSettingsJob?.cancel()
        fetchSettingsJob = settingsRepository.settings.onEach { settings ->
            _uiState.value = _uiState.value.copy(userName = settings.userName)
        }.launchIn(viewModelScope)

        fetchMedsJob?.cancel()
        fetchMedsJob = medRepository.fetchUserMeds().onEach { result ->
            when (result) {
                is ResultWrapper.Loading -> {
                    _uiState.value = _uiState.value.copy(isLoading = true, error = null)
                }
                is ResultWrapper.Success -> {
                    val meds = result.data ?: emptyList()
                    val next = calculateNextMed(meds)
                    _uiState.value = _uiState.value.copy(
                        nextMed = next,
                        isLoading = false
                    )
                }
                is ResultWrapper.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = result.message
                    )
                }
            }
        }.launchIn(viewModelScope)
    }

    private fun calculateNextMed(meds: List<UserMed>): NextMedItem? {
        if (meds.isEmpty()) return null

        val now = Calendar.getInstance()
        val currentDayOfWeek = when (now.get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> 1
            Calendar.TUESDAY -> 2
            Calendar.WEDNESDAY -> 3
            Calendar.THURSDAY -> 4
            Calendar.FRIDAY -> 5
            Calendar.SATURDAY -> 6
            Calendar.SUNDAY -> 7
            else -> 1
        }
        val currentHour = now.get(Calendar.HOUR_OF_DAY)
        val currentMinute = now.get(Calendar.MINUTE)

        var bestMed: UserMed? = null
        var bestTimeMillis: Long = Long.MAX_VALUE

        for (med in meds) {
            val nextTime = getNextOccurrenceMillis(med, now, currentDayOfWeek, currentHour, currentMinute)
            if (nextTime != null && nextTime < bestTimeMillis) {
                bestTimeMillis = nextTime
                bestMed = med
            }
        }

        val selected = bestMed ?: meds.firstOrNull() ?: return null
        val timeFormatted = formatTime(selected.hour, selected.minute)
        val dayLabel = if (bestTimeMillis != Long.MAX_VALUE) getDayLabel(bestTimeMillis, now) else "Hoje"

        return NextMedItem(
            id = selected.id.toString(),
            name = selected.name,
            dose = selected.quantityPerDose,
            time = "$dayLabel às $timeFormatted",
            hour = selected.hour,
            minute = selected.minute
        )
    }

    private fun getNextOccurrenceMillis(
        med: UserMed,
        now: Calendar,
        currentDayOfWeek: Int,
        currentHour: Int,
        currentMinute: Int
    ): Long? {
        if (med.reminderStatus == ReminderStatus.POSTPONED && med.postponedUntilAt != null && med.postponedUntilAt > System.currentTimeMillis()) {
            return med.postponedUntilAt
        }

        val nowMillis = System.currentTimeMillis()
        for (offset in 0..7) {
            val targetDay = ((currentDayOfWeek - 1 + offset) % 7) + 1
            if (med.daysOfWeek.isEmpty() || targetDay in med.daysOfWeek) {
                val cal = now.clone() as Calendar
                cal.add(Calendar.DAY_OF_YEAR, offset)
                cal.set(Calendar.HOUR_OF_DAY, med.hour)
                cal.set(Calendar.MINUTE, med.minute)
                cal.set(Calendar.SECOND, 0)
                cal.set(Calendar.MILLISECOND, 0)

                if (offset == 0) {
                    if (med.reminderStatus == ReminderStatus.TAKEN) continue
                    if (cal.timeInMillis > nowMillis) {
                        return cal.timeInMillis
                    }
                } else {
                    return cal.timeInMillis
                }
            }
        }
        return null
    }

    private fun getDayLabel(targetMillis: Long, now: Calendar): String {
        val targetCal = Calendar.getInstance().apply { timeInMillis = targetMillis }
        val nowDay = now.get(Calendar.DAY_OF_YEAR)
        val targetDay = targetCal.get(Calendar.DAY_OF_YEAR)
        val nowYear = now.get(Calendar.YEAR)
        val targetYear = targetCal.get(Calendar.YEAR)

        return when {
            nowYear == targetYear && nowDay == targetDay -> "Hoje"
            nowYear == targetYear && targetDay == nowDay + 1 -> "Amanhã"
            else -> when (targetCal.get(Calendar.DAY_OF_WEEK)) {
                Calendar.MONDAY -> "Segunda-feira"
                Calendar.TUESDAY -> "Terça-feira"
                Calendar.WEDNESDAY -> "Quarta-feira"
                Calendar.THURSDAY -> "Quinta-feira"
                Calendar.FRIDAY -> "Sexta-feira"
                Calendar.SATURDAY -> "Sábado"
                Calendar.SUNDAY -> "Domingo"
                else -> "Próxima toma"
            }
        }
    }
}