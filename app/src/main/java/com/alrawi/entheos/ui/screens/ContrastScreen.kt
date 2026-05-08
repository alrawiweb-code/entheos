package com.alrawi.entheos.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alrawi.entheos.data.contrastQuestions
import com.alrawi.entheos.ui.components.GoldDivider
import com.alrawi.entheos.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun ContrastScreen() {
    var currentQuestionIndex by remember { mutableIntStateOf(0) }
    val question = contrastQuestions[currentQuestionIndex]
    val scrollState = rememberScrollState()

    // Entrance animations
    var questionVisible by remember(currentQuestionIndex) { mutableStateOf(false) }
    var ruleVisible by remember(currentQuestionIndex) { mutableStateOf(false) }
    var answersStarted by remember(currentQuestionIndex) { mutableStateOf(false) }

    LaunchedEffect(currentQuestionIndex) {
        scrollState.scrollTo(0)
        questionVisible = false
        ruleVisible = false
        answersStarted = false
        delay(50)
        questionVisible = true
        delay(CONTRAST_QUESTION_FADE.toLong())
        ruleVisible = true
        delay(CONTRAST_RULE_EXTEND.toLong())
        answersStarted = true
    }

    val questionAlpha by animateFloatAsState(
        targetValue = if (questionVisible) 1f else 0f,
        animationSpec = tween(CONTRAST_QUESTION_FADE, easing = EntheosCurve),
        label = "questionAlpha"
    )

    val ruleWidth by animateFloatAsState(
        targetValue = if (ruleVisible) 28f else 0f,
        animationSpec = tween(CONTRAST_RULE_EXTEND, easing = EntheosCurve),
        label = "ruleWidth"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 32.dp, vertical = 32.dp),
    ) {
        // Header
        Text(
            text = "CONTRAST",
            style = Entheos.typography.labelUI,
            color = MutedText,
        )

        Spacer(Modifier.height(32.dp))

        // Question Navigation
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Previous Button
            Icon(
                imageVector = Icons.Default.KeyboardArrowLeft,
                contentDescription = "Previous Question",
                tint = if (currentQuestionIndex > 0) MutedText else androidx.compose.ui.graphics.Color.Transparent,
                modifier = Modifier
                    .size(32.dp)
                    .clickable(
                        enabled = currentQuestionIndex > 0,
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        if (currentQuestionIndex > 0) currentQuestionIndex--
                    }
            )

            // Question Text
            Text(
                text = question.question,
                style = Entheos.typography.headlineMedium.copy(
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraLight,
                    fontStyle = FontStyle.Italic,
                    lineHeight = 30.sp,
                ),
                color = PrimaryText.copy(alpha = questionAlpha),
                modifier = Modifier
                    .weight(1f)
                    .alpha(questionAlpha)
                    .padding(horizontal = 16.dp),
                textAlign = TextAlign.Center
            )

            // Next Button
            Icon(
                imageVector = Icons.Default.KeyboardArrowRight,
                contentDescription = "Next Question",
                tint = if (currentQuestionIndex < contrastQuestions.lastIndex) MutedText else androidx.compose.ui.graphics.Color.Transparent,
                modifier = Modifier
                    .size(32.dp)
                    .clickable(
                        enabled = currentQuestionIndex < contrastQuestions.lastIndex,
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        if (currentQuestionIndex < contrastQuestions.lastIndex) currentQuestionIndex++
                    }
            )
        }

        Spacer(Modifier.height(24.dp))

        // Gold rule — extends from 0 to 28dp
        Box(
            modifier = Modifier
                .width(ruleWidth.dp)
                .height(0.5.dp)
                .background(AccentGold)
                .align(Alignment.CenterHorizontally)
        )

        Spacer(Modifier.height(32.dp))

        // Tradition answers with stagger
        question.answers.forEachIndexed { index, answer ->
            StaggeredAnswerRow(
                traditionName = answer.traditionName,
                answerText = answer.answer,
                index = index,
                started = answersStarted,
            )

            if (index < question.answers.lastIndex) {
                GoldDivider(modifier = Modifier.padding(vertical = 8.dp))
            }
        }

        Spacer(Modifier.height(48.dp))
    }
}

@Composable
private fun StaggeredAnswerRow(
    traditionName: String,
    answerText: String,
    index: Int,
    started: Boolean,
) {
    var visible by remember(started) { mutableStateOf(false) }

    LaunchedEffect(started) {
        if (started) {
            delay(index * CONTRAST_ANSWER_STAGGER)
            visible = true
        } else {
            visible = false
        }
    }

    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(LIST_FADE_IN, easing = EntheosCurve),
        label = "answerAlpha_$index"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(alpha)
            .padding(vertical = 12.dp),
    ) {
        Text(
            text = traditionName.uppercase(),
            style = Entheos.typography.tabLabel,
            color = AccentGold,
        )

        Spacer(Modifier.height(8.dp))

        Text(
            text = answerText,
            style = Entheos.typography.headlineMedium.copy(
                fontSize = 13.sp,
                fontWeight = FontWeight.Light,
                fontStyle = FontStyle.Italic,
                lineHeight = 23.sp,
            ),
            color = SecondaryText,
        )
    }
}
