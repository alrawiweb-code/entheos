package com.alrawi.entheos.ui.screens

import android.os.SystemClock
import androidx.activity.compose.BackHandler
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.ui.platform.LocalView

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.hilt.navigation.compose.hiltViewModel
import android.media.RingtoneManager
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import com.alrawi.entheos.R
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alrawi.entheos.data.AmbientSound
import com.alrawi.entheos.data.TimerSound
import com.alrawi.entheos.data.traditions
import com.alrawi.entheos.ui.components.SessionAudioPanel
import com.alrawi.entheos.ui.components.SoundPickerSheet
import com.alrawi.entheos.ui.components.TimerRing
import com.alrawi.entheos.ui.components.VerticalTactileStrip
import com.alrawi.entheos.ui.components.AudioControlRow
import com.alrawi.entheos.data.ChimeConfig
import com.alrawi.entheos.ui.theme.*
import kotlinx.coroutines.delay



@Composable
fun SessionScreen(
    traditionName: String,
    practiceId: String,
    durationMinutes: Int,
    onReturn: () -> Unit,
    viewModel: SessionViewModel = hiltViewModel()
) {
    val practice = traditions
        .flatMap { it.practices }
        .firstOrNull { it.id == practiceId }
        ?: return

    LaunchedEffect(Unit) {
        viewModel.initialize(traditionName, practiceId, durationMinutes)
    }

    val sessionState by viewModel.sessionState.collectAsState()
    val remainingSeconds by viewModel.remainingSeconds.collectAsState()
    val totalSeconds by viewModel.totalSeconds.collectAsState()
    val audioConfig by viewModel.audioConfig.collectAsState()
    val isPreviewPlaying by viewModel.isPreviewPlaying.collectAsState()
    val isIdle = sessionState == SessionState.READY

    var showExitDialog by remember { mutableStateOf(false) }
    var showAmbientPicker by remember { mutableStateOf(false) }
    var showTimerPicker by remember { mutableStateOf(false) }
    var showAudioPanel by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current

    // Play haptic when complete (audio is handled by ViewModel)
    LaunchedEffect(sessionState) {
        if (sessionState == SessionState.COMPLETE) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }

    // Keep screen awake while active
    val view = LocalView.current
    DisposableEffect(sessionState) {
        val keepOn = sessionState == SessionState.RUNNING || sessionState == SessionState.PAUSED
        if (keepOn) {
            view.keepScreenOn = true
        }
        onDispose {
            if (keepOn) {
                view.keepScreenOn = false
            }
        }
    }

    // Release audio only when leaving the screen entirely
    DisposableEffect(Unit) {
        onDispose {
            viewModel.releaseAudio()
        }
    }

    // Exit confirmation
    BackHandler(enabled = sessionState == SessionState.RUNNING || sessionState == SessionState.PAUSED) {
        showExitDialog = true
    }

    if (showExitDialog) {
        AlertDialog(
            onDismissRequest = { showExitDialog = false },
            title = {
                Text(
                    text = "End Session?",
                    style = Entheos.typography.headlineMedium,
                    color = PrimaryText
                )
            },
            text = {
                Text(
                    text = "Your meditation session is still active. Are you sure you want to exit?",
                    style = Entheos.typography.bodyReading.copy(fontStyle = FontStyle.Normal, fontSize = 16.sp),
                    color = SecondaryText
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showExitDialog = false
                    onReturn()
                }) {
                    Text("End Session", color = AccentGold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showExitDialog = false }) {
                    Text("Cancel", color = SecondaryText)
                }
            },
            containerColor = Surface
        )
    }

    // Sound Pickers
    SoundPickerSheet(
        show = showAmbientPicker,
        onDismiss = { showAmbientPicker = false },
        title = "Ambient Soundscape",
        ambientSounds = AmbientSound.entries,
        selectedAmbient = audioConfig.selectedAmbient,
        onAmbientSelected = { viewModel.setAmbient(it) },
        onPreviewAmbient = { viewModel.previewAmbient(it) },
        onStopPreview = { viewModel.stopPreview() },
        isPreviewPlaying = isPreviewPlaying,
        ambientVolume = audioConfig.ambientVolume,
        onAmbientVolumeChanged = { viewModel.setAmbientVolume(it) }
    )

    SoundPickerSheet(
        show = showTimerPicker,
        onDismiss = { showTimerPicker = false },
        title = "Timer Ending & Bells",
        timerSounds = TimerSound.entries,
        selectedTimer = audioConfig.selectedTimerSound,
        onTimerSelected = { viewModel.setTimerSound(it) },
        onPreviewTimer = { viewModel.previewTimerSound(it) },
        onStopPreview = { viewModel.stopPreview() },
        isPreviewPlaying = isPreviewPlaying,
        chimeConfig = audioConfig.chimeConfig,
        onChimeConfigSelected = { viewModel.setChimeConfig(it) },
        chimeVolume = audioConfig.chimeVolume,
        onChimeVolumeChanged = { viewModel.setChimeVolume(it) }
    )

    SessionAudioPanel(
        show = showAudioPanel,
        onDismiss = { showAudioPanel = false },
        ambientEnabled = audioConfig.ambientEnabled,
        onAmbientToggle = { 
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            viewModel.toggleAmbient() 
        },
        selectedAmbient = audioConfig.selectedAmbient,
        onAmbientConfigClick = { showAmbientPicker = true },
        ambientVolume = audioConfig.ambientVolume,
        onAmbientVolumeChange = { viewModel.setAmbientVolume(it) },
        chimeConfig = audioConfig.chimeConfig,
        selectedTimer = audioConfig.selectedTimerSound,
        onTimerConfigClick = { showTimerPicker = true }
    )

    val progress = (1f - (remainingSeconds.toFloat() / totalSeconds.toFloat().coerceAtLeast(1f))).coerceIn(0f, 1f)

    // Entrance animation
    var contentVisible by remember { mutableStateOf(false) }
    var sentenceVisible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(SESSION_FADE_OUT.toLong())
        contentVisible = true
        delay(SESSION_SENTENCE_DELAY)
        sentenceVisible = true
    }

    val contentAlpha by animateFloatAsState(
        targetValue = if (contentVisible) 1f else 0f,
        animationSpec = tween(SESSION_FADE_IN, easing = EntheosCurve),
        label = "contentAlpha"
    )
    val sentenceAlpha by animateFloatAsState(
        targetValue = if (sentenceVisible) 1f else 0f,
        animationSpec = tween(SESSION_FADE_IN, easing = EntheosCurve),
        label = "sentenceAlpha"
    )

    // Ring glow on begin
    val ringAlpha by animateFloatAsState(
        targetValue = when (sessionState) {
            SessionState.RUNNING -> 0.8f
            SessionState.COMPLETE -> 1f
            else -> 0.4f
        },
        animationSpec = tween(SESSION_BEGIN_GLOW, easing = EntheosCurve),
        label = "ringAlpha"
    )

    // Guidance dims on begin
    val guidanceDim by animateFloatAsState(
        targetValue = if (sessionState == SessionState.RUNNING) 0.6f else 1f,
        animationSpec = tween(SESSION_BEGIN_DIM, easing = EntheosCurve),
        label = "guidanceDim"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmMarble),
    ) {
        // Top Row: Return and Audio
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 32.dp, vertical = 24.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Return link
            Text(
                text = "← RETURN",
                style = Entheos.typography.tabLabel,
                color = SecondaryText.copy(alpha = contentAlpha),
                modifier = Modifier
                    .alpha(contentAlpha)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ) {
                        if (sessionState == SessionState.RUNNING || sessionState == SessionState.PAUSED) {
                            showExitDialog = true
                        } else {
                            onReturn()
                        }
                    },
            )

            // Audio toggle
            AnimatedVisibility(
                visible = sessionState == SessionState.RUNNING || sessionState == SessionState.PAUSED,
                enter = fadeIn(tween(SESSION_FADE_IN, easing = EntheosCurve)),
                exit = fadeOut(tween(300)),
            ) {
                Row(
                    modifier = Modifier
                        .alpha(contentAlpha)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                        ) {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            showAudioPanel = true
                        },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "AUDIO",
                        style = Entheos.typography.tabLabel,
                        color = SecondaryText.copy(alpha = contentAlpha)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(contentAlignment = Alignment.TopEnd) {
                        androidx.compose.material3.Icon(
                            painter = painterResource(id = R.drawable.ic_tune),
                            contentDescription = "Audio Settings",
                            tint = SecondaryText.copy(alpha = contentAlpha),
                            modifier = Modifier.size(20.dp)
                        )
                        if (audioConfig.ambientEnabled) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(AccentGold)
                            )
                        }
                    }
                }
            }
        }

        // Main centered content
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .alpha(contentAlpha)
                .padding(bottom = 0.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top,
        ) {
            Spacer(modifier = Modifier.height(if (isIdle) 10.dp else 20.dp))

            // Tradition + practice label
            Text(
                text = traditionName.uppercase(),
                style = Entheos.typography.tabLabel.copy(
                    letterSpacing = 4.sp,
                ),
                color = MutedText,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = practice.name.uppercase(),
                style = Entheos.typography.labelUI,
                color = PrimaryText,
            )

            Spacer(Modifier.height(if (isIdle) 11.dp else 22.dp))

            // Guiding sentence — appears last
            Text(
                text = practice.guidingSentence,
                style = Entheos.typography.headlineMedium.copy(
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Light,
                    fontStyle = FontStyle.Italic,
                    lineHeight = 34.sp,
                ),
                color = PrimaryText.copy(alpha = sentenceAlpha * guidanceDim),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .padding(horizontal = 32.dp)
                    .alpha(sentenceAlpha),
            )

            Spacer(Modifier.height(if (isIdle) 12.dp else 14.dp))

            // Timer ring or Time Selector
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                AnimatedContent(
                    targetState = sessionState == SessionState.READY,
                    label = "TimerStateCrossfade"
                ) { isReady ->
                    if (isReady) {
                        val initialDurationIndex = practice.durations.indexOf(durationMinutes).coerceAtLeast(0)
                        Box(
                            modifier = Modifier.height(260.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            VerticalTactileStrip(
                                items = practice.durations,
                                initialIndex = initialDurationIndex,
                                itemTitle = { "$it MIN" },
                                itemSubtitle = null,
                                itemHeight = 72.dp,
                                lensHeight = 64.dp,
                                lensWidthFraction = 0.5f,
                                onItemSelected = { index ->
                                    viewModel.updateDuration(practice.durations[index])
                                }
                            )
                        }
                    } else {
                        Box(
                            modifier = Modifier.height(360.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            TimerRing(
                                progress = progress,
                                isRunning = sessionState == SessionState.RUNNING,
                                isPaused = sessionState == SessionState.PAUSED,
                                ringAlpha = ringAlpha,
                                size = 280.dp
                            )

                            val minutes = remainingSeconds / 60
                            val seconds = remainingSeconds % 60
                            Text(
                                text = "%02d:%02d".format(minutes, seconds),
                                style = Entheos.typography.displayLarge.copy(
                                    fontSize = 44.sp,
                                    letterSpacing = 4.sp,
                                ),
                                color = PrimaryText,
                            )
                        }
                    }
                }
            }

            // Time Extender
            AnimatedVisibility(
                visible = sessionState == SessionState.RUNNING || sessionState == SessionState.PAUSED,
                enter = fadeIn(tween(300)) + expandVertically(),
                exit = fadeOut(tween(300)) + shrinkVertically()
            ) {
                val canUndo by viewModel.canUndoExtension.collectAsState()

                Row(
                    modifier = Modifier.padding(top = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    // +1 MIN
                    Text(
                        text = "+ 1 MIN",
                        style = Entheos.typography.labelUI,
                        color = SecondaryText,
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(SecondarySurface)
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                viewModel.extendSession(1)
                            }
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    )

                    // +5 MIN
                    Text(
                        text = "+ 5 MIN",
                        style = Entheos.typography.labelUI,
                        color = SecondaryText,
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(SecondarySurface)
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                viewModel.extendSession(5)
                            }
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    )

                    // UNDO — only visible when there's something to undo
                    AnimatedVisibility(
                        visible = canUndo,
                        enter = fadeIn(tween(200)) + expandHorizontally(),
                        exit = fadeOut(tween(200)) + shrinkHorizontally(),
                    ) {
                        Text(
                            text = "UNDO",
                            style = Entheos.typography.labelUI,
                            color = AccentGold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(SecondarySurface)
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    viewModel.undoExtension()
                                }
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            AnimatedVisibility(
                visible = sessionState == SessionState.READY,
                enter = fadeIn(tween(300)) + expandVertically(),
                exit = fadeOut(tween(300)) + shrinkVertically()
            ) {
                AudioControlRow(
                    ambientEnabled = audioConfig.ambientEnabled,
                    onAmbientToggle = { 
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        viewModel.toggleAmbient()
                    },
                    selectedAmbient = audioConfig.selectedAmbient,
                    onAmbientConfigClick = { showAmbientPicker = true },
                    chimeConfig = audioConfig.chimeConfig,
                    onChimeToggle = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        val nextConfig = if (audioConfig.chimeConfig == ChimeConfig.OFF) ChimeConfig.START_ONLY else ChimeConfig.OFF
                        viewModel.setChimeConfig(nextConfig)
                    },
                    selectedTimer = audioConfig.selectedTimerSound,
                    onTimerConfigClick = { showTimerPicker = true },
                    modifier = Modifier.padding(horizontal = 32.dp).padding(top = if (isIdle) 8.dp else 16.dp)
                )
            }

            Spacer(Modifier.height(if (isIdle) 12.dp else 16.dp))

            // Action button
            val buttonText = when (sessionState) {
                SessionState.READY -> "BEGIN"
                SessionState.RUNNING -> "PAUSE"
                SessionState.PAUSED -> "RESUME"
                SessionState.COMPLETE -> "COMPLETE"
            }

            val isReady = sessionState == SessionState.READY
            val buttonBgColor by animateColorAsState(
                targetValue = if (isReady) AccentGold else SecondarySurface,
                animationSpec = tween(300),
                label = "buttonBg"
            )
            val buttonTextColor by animateColorAsState(
                targetValue = if (isReady) Surface else PrimaryText,
                animationSpec = tween(300),
                label = "buttonText"
            )

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .clip(RoundedCornerShape(32.dp))
                    .background(buttonBgColor)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ) {
                        when (sessionState) {
                            SessionState.READY -> haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            SessionState.RUNNING, SessionState.PAUSED -> haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            SessionState.COMPLETE -> {}
                        }
                        if (sessionState == SessionState.COMPLETE) {
                            onReturn()
                        } else {
                            viewModel.toggleSession()
                        }
                    }
                    .padding(horizontal = 48.dp, vertical = 16.dp)
            ) {
                Text(
                    text = buttonText,
                    style = Entheos.typography.labelUI.copy(
                        letterSpacing = 2.sp,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = buttonTextColor,
                )
            }

            Spacer(Modifier.height(if (isIdle) 16.dp else 24.dp))

            // Instructional note — bottom
            Text(
                text = practice.instructionalNote,
                style = Entheos.typography.headlineMedium.copy(
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Light,
                    fontStyle = FontStyle.Italic,
                    lineHeight = 22.sp,
                ),
                color = MutedText.copy(alpha = contentAlpha),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .padding(horizontal = 48.dp)
                    .alpha(contentAlpha),
            )

            Spacer(Modifier.height(8.dp))
        }
    }
}
