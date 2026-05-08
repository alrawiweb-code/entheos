package com.alrawi.entheos.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.SoundPool
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.util.Log
import androidx.annotation.OptIn
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import com.alrawi.entheos.data.AmbientSound
import com.alrawi.entheos.data.ChimeConfig
import com.alrawi.entheos.data.TimerSound
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.random.Random

/**
 * Manages multiple concurrent audio channels for meditation sessions:
 *
 * 1. **Ambient** — A dual-ExoPlayer crossfade system for seamless,
 *    gapless looping of soundscapes.
 * 2. **Noise Generator** — An AudioTrack for procedurally generated noise.
 * 3. **Chime** — A SoundPool for low-latency, one-shot bell/chime sounds.
 * 4. **Timer End** — A SoundPool for the session-completion sound.
 * 5. **Haptic** — Vibrator for the silent vibration timer cue.
 * 6. **Preview** — A separate ExoPlayer/AudioTrack for 7-second sound previews.
 * 7. **Guided** — An ExoPlayer for voice-only guided sessions.
 *
 * All channels are independently controllable and can play simultaneously.
 */
@Singleton
class MeditationAudioManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        private const val TAG = "MeditationAudio"
        private const val FADE_STEPS = 20
        private const val FADE_STEP_MS = 50L
        private const val PREVIEW_DURATION_MS = 7000L
        private const val NOISE_SAMPLE_RATE = 44100

        // Crossfade configuration
        private const val CROSSFADE_DURATION_MS = 6000L
        private const val CROSSFADE_POLL_MS = 200L
        private const val CROSSFADE_STEPS = 30
    }

    // --- Ambient channel ---
    private var ambientPlayerA: ExoPlayer? = null
    private var ambientPlayerB: ExoPlayer? = null
    private var activePlayer: ExoPlayer? = null
    private var standbyPlayer: ExoPlayer? = null
    private var ambientFadeJob: Job? = null
    private var crossfadeMonitorJob: Job? = null
    private var currentAmbientVolume = 0f
    private var targetMaxVolume = 0.7f
    private var currentRawResId: Int? = null

    // --- Noise generator (AudioTrack) ---
    private var noiseTrack: AudioTrack? = null
    private var noiseJob: Job? = null
    private var noiseFadeJob: Job? = null
    private var currentNoiseType: NoiseType? = null
    private var currentNoiseVolume = 0f

    // --- Guided channel ---
    private var guidedPlayer: ExoPlayer? = null
    private val _guidedSessionEnded = MutableSharedFlow<Unit>()
    val guidedSessionEnded: SharedFlow<Unit> = _guidedSessionEnded.asSharedFlow()

    // --- Chime channel (SoundPool) ---
    private val soundPool: SoundPool by lazy {
        SoundPool.Builder()
            .setMaxStreams(3)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            .build()
    }
    private var loadedChimeSoundId: Int? = null
    private var chimeScheduleJob: Job? = null
    private var chimeVolume: Float = 0.8f
    private var chimePlayer: ExoPlayer? = null
    private var chimeFadeOutJob: Job? = null

    // --- Preview channel ---
    private var previewPlayer: ExoPlayer? = null
    private var previewNoiseTrack: AudioTrack? = null
    private var previewJob: Job? = null
    private val _isPreviewPlaying = MutableStateFlow(false)
    val isPreviewPlaying: StateFlow<Boolean> = _isPreviewPlaying.asStateFlow()

    // --- Haptic ---
    private val vibrator: Vibrator by lazy {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            manager.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }
    }

    private var isPaused = false

    // ========================
    //  AMBIENT PLAYBACK
    // ========================

    fun startAmbient(ambient: AmbientSound, volume: Float, scope: CoroutineScope) {
        targetMaxVolume = volume.coerceIn(0f, 1f)
        stopAmbientImmediate()
        stopNoiseGenerator(scope)

        when {
            ambient.isSilence -> return
            ambient.isGenerated -> {
                val type = when (ambient) {
                    AmbientSound.BROWN_NOISE -> NoiseType.BROWN
                    AmbientSound.WHITE_NOISE -> NoiseType.WHITE
                    else -> return
                }
                startNoiseGenerator(type, volume, scope)
            }
            ambient.rawResId != null -> {
                currentRawResId = ambient.rawResId
                startCrossfadeAmbient(ambient.rawResId, scope)
            }
            else -> return
        }
    }

    @OptIn(UnstableApi::class)
    private fun startCrossfadeAmbient(rawResId: Int, scope: CoroutineScope) {
        try {
            val uri = androidx.media3.datasource.RawResourceDataSource.buildRawResourceUri(rawResId)

            val playerA = ExoPlayer.Builder(context).build().apply {
                setMediaItem(MediaItem.fromUri(uri))
                repeatMode = Player.REPEAT_MODE_OFF
                volume = 0f
                prepare()
                play()
            }

            val playerB = ExoPlayer.Builder(context).build().apply {
                setMediaItem(MediaItem.fromUri(uri))
                repeatMode = Player.REPEAT_MODE_OFF
                volume = 0f
                prepare()
            }

            ambientPlayerA = playerA
            ambientPlayerB = playerB
            activePlayer = playerA
            standbyPlayer = playerB

            fadeInPlayer(playerA, scope)
            startCrossfadeMonitor(scope)

        } catch (e: Exception) {
            Log.w(TAG, "Failed to start crossfade ambient", e)
        }
    }

    private fun startCrossfadeMonitor(scope: CoroutineScope) {
        crossfadeMonitorJob?.cancel()
        crossfadeMonitorJob = scope.launch {
            while (isActive) {
                delay(CROSSFADE_POLL_MS)
                val player = activePlayer ?: continue
                val duration = player.duration
                val position = player.currentPosition

                if (duration <= 0) continue

                val timeRemaining = duration - position
                if (timeRemaining <= CROSSFADE_DURATION_MS && timeRemaining > 0) {
                    performCrossfade(scope)
                }
            }
        }
    }

    @OptIn(UnstableApi::class)
    private suspend fun performCrossfade(scope: CoroutineScope) {
        val outgoing = activePlayer ?: return
        val incoming = standbyPlayer ?: return
        val resId = currentRawResId ?: return

        try {
            incoming.seekTo(0)
            incoming.volume = 0f
            incoming.play()
        } catch (e: Exception) { return }

        val stepDelay = CROSSFADE_DURATION_MS / CROSSFADE_STEPS
        val startVolume = targetMaxVolume

        for (i in 1..CROSSFADE_STEPS) {
            val fraction = i.toFloat() / CROSSFADE_STEPS
            val inVol = startVolume * fraction
            val outVol = startVolume * (1f - fraction)
            try {
                incoming.volume = inVol
                outgoing.volume = outVol
            } catch (_: Exception) { break }
            delay(stepDelay)
        }

        try {
            incoming.volume = targetMaxVolume
            outgoing.volume = 0f
            outgoing.pause()
        } catch (_: Exception) {}

        activePlayer = incoming
        standbyPlayer = outgoing
        currentAmbientVolume = targetMaxVolume

        try {
            val uri = androidx.media3.datasource.RawResourceDataSource.buildRawResourceUri(resId)
            outgoing.setMediaItem(MediaItem.fromUri(uri))
            outgoing.prepare()
        } catch (e: Exception) {}
    }

    fun setAmbientVolume(volume: Float) {
        targetMaxVolume = volume.coerceIn(0f, 1f)
        try { activePlayer?.volume = targetMaxVolume } catch (_: Exception) {}
        currentAmbientVolume = targetMaxVolume
        noiseTrack?.let {
            try { it.setStereoVolume(targetMaxVolume, targetMaxVolume) } catch (_: Exception) {}
        }
    }

    fun stopAmbient(scope: CoroutineScope, fadeOutMs: Long = 1000L) {
        if (currentNoiseType != null) {
            stopNoiseGenerator(scope)
            return
        }

        ambientFadeJob?.cancel()
        crossfadeMonitorJob?.cancel()
        val player = activePlayer ?: return
        val startVolume = currentAmbientVolume

        ambientFadeJob = scope.launch {
            val steps = FADE_STEPS
            val stepMs = fadeOutMs / steps
            for (i in steps downTo 0) {
                val fraction = i.toFloat() / steps
                val vol = startVolume * fraction
                try { 
                    player.volume = vol 
                } catch (_: Exception) { break }
                currentAmbientVolume = vol
                delay(stepMs)
            }
            stopAmbientImmediate()
        }
    }

    private fun stopAmbientImmediate() {
        ambientFadeJob?.cancel()
        ambientFadeJob = null
        crossfadeMonitorJob?.cancel()
        crossfadeMonitorJob = null

        try { ambientPlayerA?.stop(); ambientPlayerA?.release() } catch (_: Exception) {}
        ambientPlayerA = null
        try { ambientPlayerB?.stop(); ambientPlayerB?.release() } catch (_: Exception) {}
        ambientPlayerB = null

        activePlayer = null
        standbyPlayer = null
        currentRawResId = null
        currentAmbientVolume = 0f
    }

    private fun fadeInPlayer(player: ExoPlayer, scope: CoroutineScope) {
        ambientFadeJob?.cancel()
        ambientFadeJob = scope.launch {
            for (i in 1..FADE_STEPS) {
                val vol = targetMaxVolume * (i.toFloat() / FADE_STEPS)
                try { player.volume = vol } catch (_: Exception) { break }
                currentAmbientVolume = vol
                delay(FADE_STEP_MS)
            }
        }
    }

    // ========================
    //  NOISE GENERATOR
    // ========================

    private fun startNoiseGenerator(type: NoiseType, volume: Float, scope: CoroutineScope) {
        stopNoiseGeneratorImmediate()
        currentNoiseType = type
        targetMaxVolume = volume

        val track = createNoiseTrack()
        noiseTrack = track
        track.play()

        noiseJob = scope.launch(Dispatchers.IO) {
            generateNoise(track, type) { currentNoiseVolume }
        }
        
        fadeInNoise(scope)
    }

    private fun fadeInNoise(scope: CoroutineScope) {
        noiseFadeJob?.cancel()
        noiseFadeJob = scope.launch {
            for (i in 1..FADE_STEPS) {
                currentNoiseVolume = targetMaxVolume * (i.toFloat() / FADE_STEPS)
                delay(FADE_STEP_MS)
            }
            currentNoiseVolume = targetMaxVolume
        }
    }

    fun stopNoiseGenerator(scope: CoroutineScope, fadeOutMs: Long = 1000L) {
        noiseFadeJob?.cancel()
        val startVolume = currentNoiseVolume
        noiseFadeJob = scope.launch {
            val steps = FADE_STEPS
            val stepMs = fadeOutMs / steps
            for (i in steps downTo 0) {
                val fraction = i.toFloat() / steps
                currentNoiseVolume = startVolume * fraction
                delay(stepMs)
            }
            stopNoiseGeneratorImmediate()
        }
    }

    private fun stopNoiseGeneratorImmediate() {
        noiseJob?.cancel()
        noiseJob = null
        noiseFadeJob?.cancel()
        noiseFadeJob = null
        try { noiseTrack?.stop(); noiseTrack?.release() } catch (_: Exception) {}
        noiseTrack = null
        currentNoiseType = null
        currentNoiseVolume = 0f
    }

    private fun createNoiseTrack(): AudioTrack {
        val bufferSize = AudioTrack.getMinBufferSize(
            NOISE_SAMPLE_RATE,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        )
        return AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setSampleRate(NOISE_SAMPLE_RATE)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .build()
            )
            .setBufferSizeInBytes(bufferSize)
            .setTransferMode(AudioTrack.MODE_STREAM)
            .build()
    }

    private suspend fun generateNoise(
        track: AudioTrack, 
        type: NoiseType,
        volumeProvider: () -> Float
    ) {
        val bufferSize = AudioTrack.getMinBufferSize(
            NOISE_SAMPLE_RATE, AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT
        )
        val buffer = ShortArray(bufferSize / 2)
        var lastBrown = 0.0
        val random = Random(System.nanoTime())

        while (currentCoroutineContext().isActive) {
            val volume = volumeProvider()
            for (i in buffer.indices) {
                val sample = when (type) {
                    NoiseType.WHITE -> (random.nextDouble() * 2.0 - 1.0)
                    NoiseType.BROWN -> {
                        lastBrown += (random.nextDouble() * 2.0 - 1.0) * 0.02
                        lastBrown = lastBrown.coerceIn(-1.0, 1.0)
                        lastBrown
                    }
                }
                buffer[i] = (sample * volume * 32767).toInt().coerceIn(-32768, 32767).toShort()
            }
            try { track.write(buffer, 0, buffer.size) } catch (_: Exception) { break }
        }
    }

    // ========================
    //  GUIDED SESSION
    // ========================

    @OptIn(UnstableApi::class)
    fun startGuidedSession(rawResId: Int, scope: CoroutineScope) {
        stopGuidedSession()
        try {
            val uri = androidx.media3.datasource.RawResourceDataSource.buildRawResourceUri(rawResId)
            val player = ExoPlayer.Builder(context).build().apply {
                setMediaItem(MediaItem.fromUri(uri))
                repeatMode = Player.REPEAT_MODE_OFF // Plays once
                prepare()
                play()
            }
            guidedPlayer = player

            player.addListener(object : Player.Listener {
                override fun onPlaybackStateChanged(playbackState: Int) {
                    if (playbackState == Player.STATE_ENDED) {
                        scope.launch { _guidedSessionEnded.emit(Unit) }
                    }
                }
            })
        } catch (e: Exception) {
            Log.w(TAG, "Failed to start guided session", e)
        }
    }

    fun stopGuidedSession() {
        try {
            guidedPlayer?.stop()
            guidedPlayer?.release()
        } catch (_: Exception) {}
        guidedPlayer = null
    }

    // ========================
    //  CHIME SCHEDULING
    // ========================

    fun scheduleChimes(
        chimeConfig: ChimeConfig,
        totalSeconds: Int,
        timerSound: TimerSound,
        volume: Float,
        scope: CoroutineScope,
    ) {
        cancelChimes()
        chimeVolume = volume.coerceIn(0f, 1f)

        if (chimeConfig == ChimeConfig.OFF || timerSound.isHapticOnly) return

        val chimeTimes = chimeConfig.chimeTimes(totalSeconds)
        if (chimeTimes.isEmpty()) return

        val resId = timerSound.rawResId ?: return

        try {
            chimePlayer?.stop()
            chimePlayer?.release()
        } catch (_: Exception) {}

        val audioAttributes = androidx.media3.common.AudioAttributes.Builder()
            .setUsage(androidx.media3.common.C.USAGE_MEDIA)
            .setContentType(androidx.media3.common.C.AUDIO_CONTENT_TYPE_MUSIC)
            .build()

        chimePlayer = ExoPlayer.Builder(context)
            .setAudioAttributes(audioAttributes, true)
            .build().apply {
            val uri = androidx.media3.datasource.RawResourceDataSource.buildRawResourceUri(resId)
            setMediaItem(MediaItem.fromUri(uri))
            repeatMode = Player.REPEAT_MODE_OFF
            this.volume = chimeVolume
        }

        chimeScheduleJob = scope.launch {
            val chimeMs = chimeTimes.map { it * 1000L }
            var lastFireTime = 0L

            for (fireAtMs in chimeMs) {
                val delayMs = fireAtMs - lastFireTime
                if (delayMs > 0) delay(delayMs)
                
                playChimeWithFadeout(scope)
                
                lastFireTime = fireAtMs
            }
        }
    }

    @OptIn(UnstableApi::class)
    private fun playChimeWithFadeout(scope: CoroutineScope) {
        val player = chimePlayer ?: return
        chimeFadeOutJob?.cancel()
        
        try {
            player.seekTo(0)
            player.volume = chimeVolume
            player.prepare()
            player.play()
        } catch (_: Exception) {}

        chimeFadeOutJob = scope.launch {
            // Wait until the player duration is known
            while (player.duration <= 0 && isActive) {
                delay(100)
            }
            if (!isActive) return@launch

            val duration = player.duration
            val fadeMs = minOf(3000L, duration / 3) // At most 3-second gradual fade out at the end, or 1/3 of duration
            val fadeStartMs = maxOf(0L, duration - fadeMs)

            // Wait until we reach the fade start position
            while (player.currentPosition < fadeStartMs && isActive) {
                delay(200)
            }
            if (!isActive) return@launch

            // Gradual fade down
            if (fadeMs > 0) {
                val steps = 20
                val stepMs = fadeMs / steps
                for (i in steps downTo 0) {
                    if (!isActive) break
                    val fraction = i.toFloat() / steps
                    try { player.volume = chimeVolume * fraction } catch (_: Exception) {}
                    delay(stepMs)
                }
            }
            try { player.pause() } catch (_: Exception) {}
        }
    }

    fun cancelChimes() {
        chimeScheduleJob?.cancel()
        chimeScheduleJob = null
        chimeFadeOutJob?.cancel()
        chimeFadeOutJob = null
        try { chimePlayer?.stop(); chimePlayer?.release() } catch (_: Exception) {}
        chimePlayer = null
    }

    // ========================
    //  TIMER END SOUND
    // ========================

    fun playTimerEndSound(timerSound: TimerSound, volume: Float, scope: CoroutineScope) {
        if (timerSound.isHapticOnly) {
            playHapticCue()
            return
        }

        val resId = timerSound.rawResId
        if (resId == null) {
            playHapticCue()
            return
        }

        try {
            chimePlayer?.stop()
            chimePlayer?.release()
        } catch (_: Exception) {}

        chimeVolume = volume.coerceIn(0f, 1f)

        val audioAttributes = androidx.media3.common.AudioAttributes.Builder()
            .setUsage(androidx.media3.common.C.USAGE_MEDIA)
            .setContentType(androidx.media3.common.C.AUDIO_CONTENT_TYPE_MUSIC)
            .build()

        chimePlayer = ExoPlayer.Builder(context)
            .setAudioAttributes(audioAttributes, true)
            .build().apply {
            val uri = androidx.media3.datasource.RawResourceDataSource.buildRawResourceUri(resId)
            setMediaItem(MediaItem.fromUri(uri))
            repeatMode = Player.REPEAT_MODE_OFF
            this.volume = chimeVolume
        }

        playChimeWithFadeout(scope)
    }

    fun playHapticCue() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val timings = longArrayOf(0, 200, 150, 200, 150, 300)
                val amplitudes = intArrayOf(0, 80, 0, 80, 0, 120)
                vibrator.vibrate(VibrationEffect.createWaveform(timings, amplitudes, -1))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(longArrayOf(0, 200, 150, 200, 150, 300), -1)
            }
        } catch (e: Exception) {}
    }

    fun playCompletionHaptic() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                // A more triumphant triple pulse
                val timings = longArrayOf(0, 100, 100, 150, 100, 250)
                val amplitudes = intArrayOf(0, 100, 0, 150, 0, 255)
                vibrator.vibrate(VibrationEffect.createWaveform(timings, amplitudes, -1))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(longArrayOf(0, 100, 100, 150, 100, 250), -1)
            }
        } catch (e: Exception) {}
    }

    // ========================
    //  PREVIEW PLAYBACK
    // ========================

    @OptIn(UnstableApi::class)
    fun startPreview(ambient: AmbientSound, scope: CoroutineScope) {
        stopPreview()

        when {
            ambient.isSilence -> return
            ambient.isGenerated -> {
                val type = when (ambient) {
                    AmbientSound.BROWN_NOISE -> NoiseType.BROWN
                    AmbientSound.WHITE_NOISE -> NoiseType.WHITE
                    else -> return
                }
                startNoisePreview(type, scope)
            }
            ambient.rawResId != null -> {
                val startTimeMs = if (ambient == AmbientSound.OM_CHANT || ambient == AmbientSound.SOFT_PIANO) {
                    10000L
                } else {
                    0L
                }
                startExoPlayerPreview(ambient.rawResId, scope, startTimeMs)
            }
            else -> return
        }
    }

    fun startTimerPreview(timerSound: TimerSound) {
        if (timerSound.isHapticOnly) {
            playHapticCue()
            return
        }

        val resId = timerSound.rawResId ?: return
        try {
            val soundId = soundPool.load(context, resId, 1)
            soundPool.setOnLoadCompleteListener { pool, id, status ->
                if (status == 0 && id == soundId) {
                    pool.play(soundId, 0.8f, 0.8f, 1, 0, 1f)
                    _isPreviewPlaying.value = true
                    // Hacky way to reset it after a guess of 4 seconds
                    CoroutineScope(Dispatchers.Main).launch {
                        delay(4000)
                        _isPreviewPlaying.value = false
                    }
                }
            }
        } catch (e: Exception) {}
    }

    @OptIn(UnstableApi::class)
    private fun startExoPlayerPreview(rawResId: Int, scope: CoroutineScope, startTimeMs: Long = 0) {
        try {
            val player = ExoPlayer.Builder(context).build().apply {
                val uri = androidx.media3.datasource.RawResourceDataSource.buildRawResourceUri(rawResId)
                setMediaItem(MediaItem.fromUri(uri))
                if (startTimeMs > 0) seekTo(startTimeMs)
                repeatMode = Player.REPEAT_MODE_ONE
                volume = 0.6f
                prepare()
                play()
            }
            previewPlayer = player
            _isPreviewPlaying.value = true

            previewJob = scope.launch {
                delay(PREVIEW_DURATION_MS)
                stopPreview()
            }
        } catch (e: Exception) {}
    }

    private fun startNoisePreview(type: NoiseType, scope: CoroutineScope) {
        val track = createNoiseTrack()
        previewNoiseTrack = track
        track.play()
        _isPreviewPlaying.value = true

        previewJob = scope.launch(Dispatchers.IO) {
            val generateJob = launch { generateNoise(track, type) { 0.5f } }
            delay(PREVIEW_DURATION_MS)
            generateJob.cancel()
            stopPreview()
        }
    }

    fun stopPreview() {
        previewJob?.cancel()
        previewJob = null
        try { previewPlayer?.stop(); previewPlayer?.release() } catch (_: Exception) {}
        previewPlayer = null
        try { previewNoiseTrack?.stop(); previewNoiseTrack?.release() } catch (_: Exception) {}
        previewNoiseTrack = null
        _isPreviewPlaying.value = false
        currentNoiseVolume = 0f // Reset noise volume after preview
    }

    fun togglePreview() {
        if (_isPreviewPlaying.value) {
            stopPreview()
        }
    }

    // ========================
    //  PAUSE / RESUME / RELEASE
    // ========================

    fun pauseAll(scope: CoroutineScope) {
        isPaused = true
        crossfadeMonitorJob?.cancel()
        
        // Fast 400ms fade out for pause
        scope.launch {
            val steps = 8
            val stepMs = 50L
            val startAmbVol = currentAmbientVolume
            val startNoiseVol = currentNoiseVolume
            
            for (i in steps downTo 0) {
                val fraction = i.toFloat() / steps
                try { 
                    activePlayer?.volume = startAmbVol * fraction
                    currentNoiseVolume = startNoiseVol * fraction
                    chimePlayer?.volume = chimeVolume * fraction
                } catch (_: Exception) {}
                delay(stepMs)
            }
            
            try { 
                ambientPlayerA?.pause()
                ambientPlayerB?.pause() 
                noiseTrack?.pause()
                guidedPlayer?.pause()
                chimePlayer?.pause()
            } catch (_: Exception) {}
            
            cancelChimes()
        }
    }

    fun resumeAll(scope: CoroutineScope) {
        isPaused = false
        try { 
            activePlayer?.play()
            noiseTrack?.play()
            guidedPlayer?.play()
            chimePlayer?.play()
        } catch (_: Exception) {}

        if (activePlayer != null && currentRawResId != null) startCrossfadeMonitor(scope)
        
        if (currentNoiseType != null) {
            // Re-generate noise if it was active
            noiseJob?.cancel()
            noiseJob = scope.launch(Dispatchers.IO) {
                generateNoise(noiseTrack!!, currentNoiseType!!) { currentNoiseVolume }
            }
        }

        // Smooth fade back in
        scope.launch {
            val steps = 10
            val stepMs = 50L
            for (i in 1..steps) {
                val fraction = i.toFloat() / steps
                try {
                    activePlayer?.volume = targetMaxVolume * fraction
                    currentNoiseVolume = targetMaxVolume * fraction
                } catch (_: Exception) {}
                delay(stepMs)
            }
        }
    }

    fun releaseAll() {
        stopAmbientImmediate()
        stopNoiseGeneratorImmediate()
        stopGuidedSession()
        cancelChimes()
        stopPreview()
        try { loadedChimeSoundId?.let { soundPool.unload(it) } } catch (_: Exception) {}
        loadedChimeSoundId = null
        isPaused = false
    }
}

enum class NoiseType {
    WHITE, BROWN
}
