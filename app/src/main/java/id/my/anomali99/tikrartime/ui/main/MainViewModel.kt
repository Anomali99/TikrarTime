package id.my.anomali99.tikrartime.ui.main

import android.content.SharedPreferences
import androidx.lifecycle.ViewModel
import id.my.anomali99.tikrartime.data.model.SessionData
import id.my.anomali99.tikrartime.data.repository.MemorizationRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Calendar
import java.util.Date

data class HomeStats(val totalPoints: Int, val streakDays: Int)

class MainViewModel(private val repository: MemorizationRepository) : ViewModel() {

    private val _history = MutableStateFlow<List<SessionData>>(emptyList())
    val history: StateFlow<List<SessionData>> = _history.asStateFlow()

    private val _stats = MutableStateFlow(HomeStats(0, 0))
    val stats: StateFlow<HomeStats> = _stats.asStateFlow()

    private val prefsListener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
        if (key == "history") {
            loadData()
        }
    }

    init {
        repository.prefs.registerOnSharedPreferenceChangeListener(prefsListener)
        loadData()
    }

    fun refreshData() {
        loadData()
    }

    // --- ACTIONS BARU ---
    fun deleteSession(session: SessionData) {
        repository.deleteSession(session.timestamp)
        // Data akan auto-reload via listener
    }

    fun updateSessionNote(session: SessionData, newNote: String) {
        repository.updateSessionNote(session.timestamp, newNote)
    }
    // --------------------

    private fun loadData() {
        val data = repository.getAllSessions()
        _history.value = data

        val totalPoints = data.sumOf { it.getPoints() }
        val streak = calculateConsecutiveStreak(data)

        _stats.value = HomeStats(totalPoints, streak)
    }

    private fun calculateConsecutiveStreak(data: List<SessionData>): Int {
        if (data.isEmpty()) return 0

        val uniqueDates = data.map {
            val cal = Calendar.getInstance()
            cal.time = Date(it.timestamp)
            cal.set(Calendar.HOUR_OF_DAY, 0)
            cal.set(Calendar.MINUTE, 0)
            cal.set(Calendar.SECOND, 0)
            cal.set(Calendar.MILLISECOND, 0)
            cal.timeInMillis
        }.distinct().sortedDescending()

        if (uniqueDates.isEmpty()) return 0

        var streak = 0
        val today = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        val yesterday = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, -1)
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        val lastHafalan = uniqueDates[0]
        if (lastHafalan != today && lastHafalan != yesterday) {
            return 0
        }

        var currentCheck = lastHafalan
        streak = 1

        for (i in 1 until uniqueDates.size) {
            val prevDate = uniqueDates[i]
            val expectedPrev = Calendar.getInstance().apply {
                timeInMillis = currentCheck
                add(Calendar.DAY_OF_YEAR, -1)
            }.timeInMillis

            if (prevDate == expectedPrev) {
                streak++
                currentCheck = prevDate
            } else {
                break
            }
        }

        return streak
    }

    override fun onCleared() {
        super.onCleared()
        repository.prefs.unregisterOnSharedPreferenceChangeListener(prefsListener)
    }
}