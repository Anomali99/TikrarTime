package id.my.anomali99.tikrartime.ui.overlay

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.my.anomali99.tikrartime.data.repository.MemorizationRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

enum class TimerMode {
    STOPWATCH,
    COUNTDOWN
}

class OverlayViewModel(private val repository: MemorizationRepository) : ViewModel() {

    var isTimerRunning by mutableStateOf(false)
        private set

    var timeSeconds by mutableStateOf(0L)
        private set

    var initialDuration by mutableStateOf(0L)
        private set

    var tikrarCount by mutableStateOf(0)
        private set

    var isFocusMode by mutableStateOf(false)
        private set

    var isRightSide by mutableStateOf(false)
        private set

    var timerMode by mutableStateOf(TimerMode.STOPWATCH)
        private set

    var isTimeUp by mutableStateOf(false)
        private set

    var playAlarmTrigger by mutableStateOf(false)
        private set

    private var timerJob: Job? = null

    val elapsedSeconds: Long
        get() = if (timerMode == TimerMode.COUNTDOWN) {
            if (initialDuration > timeSeconds) initialDuration - timeSeconds else 0
        } else {
            timeSeconds
        }

    fun setCountdownDuration(minutes: Int) {
        timerMode = TimerMode.COUNTDOWN
        timeSeconds = (minutes * 60).toLong()
        initialDuration = timeSeconds
        isTimeUp = false
    }

    fun switchToStopwatch() {
        timerMode = TimerMode.STOPWATCH
        timeSeconds = 0
        isTimeUp = false
    }

    fun toggleTimer() {
        isTimerRunning = !isTimerRunning
        if (isTimerRunning) {
            startTimer()
        } else {
            timerJob?.cancel()
        }
    }

    fun addTime(seconds: Long) {
        timeSeconds += seconds
        // Jika countdown, kita perlu update initialDuration juga agar 'elapsedTime' tetap konsisten
        // ATAU kita biarkan initialDuration tetap, yang berarti tambahan waktu dianggap "bonus"
        // yang mengurangi durasi 'elapsed' (karena user mundur lagi).
        // Tapi logic paling masuk akal: hanya tambah sisa waktu.
        if (isTimeUp && timeSeconds > 0) {
            isTimeUp = false
        }
    }

    fun onAlarmPlayed() {
        playAlarmTrigger = false
    }

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (isTimerRunning) {
                delay(1000)

                if (timerMode == TimerMode.COUNTDOWN) {
                    if (timeSeconds > 0) {
                        timeSeconds--
                    }

                    if (timeSeconds <= 0) {
                        timeSeconds = 0
                        isTimeUp = true
                        playAlarmTrigger = true
                        isTimerRunning = false
                        break
                    }
                } else {
                    timeSeconds++
                }
            }
        }
    }

    fun incrementTikrar() { tikrarCount++ }
    fun decrementTikrar() { if (tikrarCount > 0) tikrarCount-- }

    fun toggleFocusMode() { isFocusMode = !isFocusMode }

    fun updateSide(isRight: Boolean) {
        isRightSide = isRight
    }

    fun saveSession(note: String) {
        val durationToSave = elapsedSeconds

        val finalDuration = if(isTimeUp && timerMode == TimerMode.COUNTDOWN) initialDuration else durationToSave

        if (finalDuration > 0) {
            repository.saveSession(finalDuration, tikrarCount, note)
        }
        resetState()
    }

    fun resetState() {
        isTimerRunning = false
        timerJob?.cancel()
        timeSeconds = 0
        tikrarCount = 0
        isTimeUp = false
        initialDuration = 0
        timerMode = TimerMode.STOPWATCH
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }
}