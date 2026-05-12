package com.alrawi.entheos.ui.screens

import android.os.SystemClock
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alrawi.entheos.audio.MeditationAudioManager
import com.alrawi.entheos.data.AudioConfig
import com.alrawi.entheos.data.ChimeConfig
import com.alrawi.entheos.data.SessionDao
import com.alrawi.entheos.data.SessionHistory
import com.alrawi.entheos.data.SoundPreferencesManager
import com.alrawi.entheos.data.AmbientSound
import com.alrawi.entheos.data.TimerSound
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class SessionState { READY, RUNNING, PAUSED, COMPLETE }

@HiltViewModel
class SessionViewModel @Inject constructor(
    private val sessionDao: SessionDao,
    private val audioManager: MeditationAudioManager,
    private val soundPrefs: SoundPreferencesManager,
) : ViewModel() {

    private val _sessionState = MutableStateFlow(SessionState.READY)
    val sessionState: StateFlow<SessionState> = _sessionState.asStateFlow()

    private val _remainingSeconds = MutableStateFlow(0)
    val remainingSeconds: StateFlow<Int> = _remainingSeconds.asStateFlow()

    private val _audioConfig = MutableStateFlow(AudioConfig())
    val audioConfig: StateFlow<AudioConfig> = _audioConfig.asStateFlow()

    private val _totalSeconds = MutableStateFlow(0)
    val totalSeconds: StateFlow<Int> = _totalSeconds.asStateFlow()

    private var durationMinutes: Int = 0
    private var traditionName: String = ""
    private var practiceId: String = ""
    private var targetEndTime: Long = 0L

    init {
        // Observe user's saved sound preferences and sync with our active AudioConfig
        soundPrefs.soundPreferences.onEach { prefs ->
            _audioConfig.value = _audioConfig.value.copy(
                ambientEnabled = prefs.ambientEnabled,
                selectedAmbient = prefs.ambient,
                selectedTimerSound = prefs.timerSound,
                ambientVolume = prefs.ambientVolume,
                chimeConfig = prefs.chimeConfig,
                chimeVolume = prefs.chimeVolume
            )
            // If ambient is already playing, adjust its volume in real-time
            if (_sessionState.value == SessionState.RUNNING && _audioConfig.value.ambientEnabled) {
                audioManager.setAmbientVolume(prefs.ambientVolume)
            }
        }.launchIn(viewModelScope)

        // Observe guided session end
        audioManager.guidedSessionEnded.onEach {
            // Can be used to trigger UI changes or notifications
        }.launchIn(viewModelScope)
    }

    fun initialize(tradition: String, practice: String, minutes: Int) {
        if (durationMinutes == 0) {
            traditionName = tradition
            practiceId = practice
            durationMinutes = minutes
            _remainingSeconds.value = minutes * 60
            _totalSeconds.value = minutes * 60
        }
    }

    fun updateDuration(minutes: Int) {
        if (_sessionState.value == SessionState.READY) {
            durationMinutes = minutes
            _remainingSeconds.value = minutes * 60
            _totalSeconds.value = minutes * 60
        }
    }

    // --- Audio Controls ---

    fun toggleAmbient() {
        val newState = !_audioConfig.value.ambientEnabled
        _audioConfig.value = _audioConfig.value.copy(ambientEnabled = newState)
        viewModelScope.launch { soundPrefs.saveAmbientEnabled(newState) }
        
        // Handle immediate toggle during an active session
        if (_sessionState.value == SessionState.RUNNING) {
            if (newState) {
                audioManager.startAmbient(
                    _audioConfig.value.selectedAmbient, 
                    _audioConfig.value.ambientVolume, 
                    viewModelScope
                )
            } else {
                audioManager.stopAmbient(viewModelScope)
            }
        }
    }

    fun setChimeConfig(config: ChimeConfig) {
        _audioConfig.value = _audioConfig.value.copy(chimeConfig = config)
        viewModelScope.launch { soundPrefs.saveChimeConfig(config) }
        
        if (_sessionState.value == SessionState.RUNNING) {
            rescheduleChimes()
        }
    }

    fun setChimeVolume(volume: Float) {
        viewModelScope.launch { soundPrefs.saveChimeVolume(volume) }
        // audioManager uses the updated volume next time it plays a chime
    }

    fun setAmbient(ambient: AmbientSound) {
        viewModelScope.launch { soundPrefs.saveAmbient(ambient) }
        if (_sessionState.value == SessionState.RUNNING && _audioConfig.value.ambientEnabled) {
            audioManager.startAmbient(ambient, _audioConfig.value.ambientVolume, viewModelScope)
        }
    }

    fun setTimerSound(timerSound: TimerSound) {
        viewModelScope.launch { soundPrefs.saveTimerSound(timerSound) }
        // If we are currently running, reschedule chimes to use the new sound
        if (_sessionState.value == SessionState.RUNNING) {
            rescheduleChimes()
        }
    }

    fun setAmbientVolume(volume: Float) {
        viewModelScope.launch { soundPrefs.saveAmbientVolume(volume) }
    }

    // --- Previews ---

    val isPreviewPlaying: StateFlow<Boolean> = audioManager.isPreviewPlaying

    fun previewAmbient(ambient: AmbientSound) {
        audioManager.startPreview(ambient, viewModelScope)
    }

    fun previewTimerSound(timerSound: TimerSound) {
        audioManager.startTimerPreview(timerSound, viewModelScope)
    }

    fun stopPreview() {
        audioManager.stopPreview()
    }

    // --- Session Extensions & Guided ---

    val guidedMinDurationSeconds: StateFlow<Int> = MutableStateFlow(0).asStateFlow() // Future guided

    private val _extensionHistory = MutableStateFlow<List<Int>>(emptyList())
    val canUndoExtension: StateFlow<Boolean> = _extensionHistory.map { it.isNotEmpty() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    fun extendSession(minutes: Int) {
        val added = minutes * 60
        _remainingSeconds.value += added
        _totalSeconds.value += added
        targetEndTime += added * 1000L
        durationMinutes += minutes
        _extensionHistory.value = _extensionHistory.value + minutes
        rescheduleChimes()
    }

    fun undoExtension() {
        val history = _extensionHistory.value
        if (history.isEmpty()) return
        
        val lastMins = history.last()
        val removed = lastMins * 60
        
        _remainingSeconds.value = (_remainingSeconds.value - removed).coerceAtLeast(1)
        _totalSeconds.value = (_totalSeconds.value - removed).coerceAtLeast(1)
        targetEndTime -= removed * 1000L
        durationMinutes = (durationMinutes - lastMins).coerceAtLeast(1)
        
        _extensionHistory.value = history.dropLast(1)
        rescheduleChimes()
    }

    private fun rescheduleChimes() {
        audioManager.scheduleChimes(
            chimeConfig = _audioConfig.value.chimeConfig,
            totalSeconds = _remainingSeconds.value,
            timerSound = _audioConfig.value.selectedTimerSound,
            volume = _audioConfig.value.chimeVolume,
            scope = viewModelScope
        )
    }

    // --- Session Lifecycle ---

    fun toggleSession() {
        when (_sessionState.value) {
            SessionState.READY -> startSession()
            SessionState.RUNNING -> pauseSession()
            SessionState.PAUSED -> resumeSession()
            SessionState.COMPLETE -> {}
        }
    }

    private fun startSession() {
        _sessionState.value = SessionState.RUNNING
        targetEndTime = SystemClock.elapsedRealtime() + (_remainingSeconds.value * 1000L)

        val config = _audioConfig.value

        if (config.ambientEnabled) {
            audioManager.startAmbient(
                ambient = config.selectedAmbient,
                volume = config.ambientVolume,
                scope = viewModelScope
            )
        }

        if (config.chimeConfig != ChimeConfig.OFF) {
            audioManager.scheduleChimes(
                chimeConfig = config.chimeConfig,
                totalSeconds = durationMinutes * 60,
                timerSound = config.selectedTimerSound,
                volume = config.chimeVolume,
                scope = viewModelScope,
            )
        }

        runTimer()
    }

    private fun pauseSession() {
        _sessionState.value = SessionState.PAUSED
        audioManager.pauseAll(viewModelScope)
    }

    private fun resumeSession() {
        _sessionState.value = SessionState.RUNNING
        targetEndTime = SystemClock.elapsedRealtime() + (_remainingSeconds.value * 1000L)
        audioManager.resumeAll(viewModelScope)
        rescheduleChimes()
        runTimer()
    }

    private fun runTimer() {
        viewModelScope.launch {
            while (_sessionState.value == SessionState.RUNNING && _remainingSeconds.value > 0) {
                delay(100L)
                val now = SystemClock.elapsedRealtime()
                val remaining = maxOf(0, ((targetEndTime - now) / 1000L).toInt())
                _remainingSeconds.value = remaining
                
                if (remaining <= 0) {
                    completeSession()
                }
            }
        }
    }

    private fun completeSession() {
        if (_sessionState.value != SessionState.COMPLETE) {
            _sessionState.value = SessionState.COMPLETE

            // Graceful audio fadeout
            audioManager.stopAmbient(viewModelScope, fadeOutMs = 2000L)
            
            // Play completion chime/vibration
            audioManager.playTimerEndSound(_audioConfig.value.selectedTimerSound, _audioConfig.value.chimeVolume, viewModelScope)

            viewModelScope.launch {
                sessionDao.insertSession(
                    SessionHistory(
                        traditionName = traditionName,
                        practiceId = practiceId,
                        durationMinutes = durationMinutes
                    )
                )
            }
        }
    }

    /** Called from SessionScreen's DisposableEffect to clean up audio on exit. */
    fun releaseAudio() {
        audioManager.releaseAll()
    }

    override fun onCleared() {
        super.onCleared()
        audioManager.releaseAll()
    }
}
