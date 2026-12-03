package com.test.nbackgame

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.test.nbackgame.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun SpatialNBackScreen(
    username: String,
    onNavigateToReport: (NBackTestResult) -> Unit,
    onBackToMenu: () -> Unit
) {
    val engine = remember { NBackEngine(username) }

    BackHandler(enabled = engine.isPlaying) { }

    LaunchedEffect(engine.isPlaying) {
        if (!engine.isPlaying) return@LaunchedEffect

        engine.prepareBlock()
        delay(1200L)

        while (engine.currentTrial < engine.totalTrials) {
            engine.generateNextTrial()
            delay(500L)

            engine.hideStimulus()

            if (engine.isTutorial1Step && engine.currentTrial >= engine.effectiveN) {
                var waitedMs = 0L
                val stepMs = 100L
                while (waitedMs < NBackTutorialHelper.TUTORIAL_1STEP_WAIT_MS && !engine.hasAnsweredInCurrentTrial && engine.isPlaying) {
                    delay(stepMs)
                    waitedMs += stepMs
                }
                engine.finalizeCurrentTrial()
                delay(1200L)
            } else {
                delay(2000L)
                engine.finalizeCurrentTrial()
            }
        }

        val reportResult = engine.finishBlock()
        if (reportResult != null) {
            onNavigateToReport(reportResult)
        }
    }

    Row(
        modifier = Modifier
            .fillMaxSize()
            .background(CogBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // ЛЕВАЯ КОЛОНКА: Симметричный отступ под одноклавишный протокол
        Spacer(
            modifier = Modifier
                .width(105.dp)
                .fillMaxHeight()
        )

        // ЦЕНТРАЛЬНАЯ КОЛОНКА: Инструкция, Сетка 3х3 или Экран прерывания
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .padding(horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = when {
                        engine.nParam == 0 -> "ПРОБНЫЙ (ЦЕНТР)"
                        engine.isTutorial0Step -> "ОБУЧЕНИЕ: 0-ШАГ (6 ХОДОВ)"
                        engine.isTutorial1Step -> "ТРЕНИРОВКА: 1-ШАГ (10 ХОДОВ)"
                        else -> "УРОВЕНЬ: ${engine.nParam - 1}-ШАГ"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    color = CogPrimaryBlue
                )
                Button(
                    onClick = { engine.isPlaying = false; onBackToMenu() },
                    colors = ButtonDefaults.buttonColors(containerColor = CogSurfaceVariant),
                    modifier = Modifier.height(36.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp)
                ) {
                    Text(
                        text = "В МЕНЮ",
                        style = MaterialTheme.typography.labelMedium,
                        color = CogTextPrimary
                    )
                }
            }

            if (engine.isAborted) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF2C1616)),
                    modifier = Modifier
                        .widthIn(max = 500.dp)
                        .fillMaxWidth()
                        .border(1.dp, CogDangerRed, RoundedCornerShape(12.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "ТЕСТ НЕ ПРОЙДЕН",
                            style = MaterialTheme.typography.titleMedium,
                            color = CogDangerRed
                        )
                        Text(
                            text = engine.feedbackMessage,
                            style = MaterialTheme.typography.bodyMedium,
                            color = CogTextPrimary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else if (engine.showInstructions) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = CogSurface),
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .widthIn(max = if (engine.isAnyTutorial) 720.dp else 580.dp)
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                        .border(1.dp, CogBorder, RoundedCornerShape(10.dp))
                ) {
                    Column(
                        modifier = Modifier
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 20.dp, vertical = 14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "ИНСТРУКЦИЯ:",
                            style = MaterialTheme.typography.titleMedium,
                            color = CogWarningAmber
                        )

                        if (engine.isTutorial1Step) {
                            Text(
                                text = TestInstructions.NBACK_1STEP_TUTORIAL_TOP,
                                style = MaterialTheme.typography.bodyMedium,
                                color = CogTextPrimary,
                                textAlign = TextAlign.Center
                            )
                            TestInstructions.NBack1StepVisualGuide()
                            Text(
                                text = TestInstructions.NBACK_1STEP_TUTORIAL_BOTTOM,
                                style = MaterialTheme.typography.bodyMedium,
                                color = CogTextPrimary,
                                textAlign = TextAlign.Center
                            )
                        } else {
                            Text(
                                text = when {
                                    engine.nParam == 0 -> TestInstructions.NBACK_CENTER_WARMUP
                                    engine.isTutorial0Step -> TestInstructions.NBACK_1BACK_TUTORIAL
                                    else -> TestInstructions.nbackMainLevel(engine.nParam)
                                },
                                style = MaterialTheme.typography.bodyLarge,
                                textAlign = TextAlign.Center
                            )

                            if (engine.isTutorial0Step) {
                                TestInstructions.NBack0StepVisualGuide()
                            }
                        }
                    }
                }
            }
            else {
                BoxWithConstraints(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    val gap = 8.dp
                    val maxGridSide = minOf(maxWidth, maxHeight) * 0.92f
                    val cellSize = ((maxGridSide - gap * 2) / 3f).coerceIn(55.dp, 126.dp)

                    Column(verticalArrangement = Arrangement.spacedBy(gap)) {
                        for (row in 0..2) {
                            Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                                for (col in 0..2) {
                                    val isLit = engine.activeCell == (row * 3 + col)
                                    Box(
                                        modifier = Modifier
                                            .size(cellSize)
                                            .background(
                                                if (isLit) CogPrimaryBlue else CogSurface,
                                                shape = RoundedCornerShape(8.dp)
                                            )
                                            .border(
                                                1.5.dp,
                                                if (isLit) CogLightBlue else CogBorder,
                                                shape = RoundedCornerShape(8.dp)
                                            )
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                if (!engine.isAborted) {
                    val isLargeFeedback = engine.isAnyTutorial &&
                            (engine.feedbackMessage.startsWith("✅") || engine.feedbackMessage.startsWith("❌"))
                    val feedbackColor = when {
                        engine.feedbackMessage.startsWith("✅") -> CogSuccessGreen
                        engine.feedbackMessage.startsWith("❌") -> CogDangerRed
                        else -> CogWarningAmber
                    }

                    Text(
                        text = engine.feedbackMessage,
                        color = feedbackColor,
                        style = if (isLargeFeedback) {
                            MaterialTheme.typography.headlineMedium
                        } else {
                            MaterialTheme.typography.labelMedium
                        },
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                }

                if (engine.isAborted) {
                    Button(
                        onClick = { onBackToMenu() },
                        colors = ButtonDefaults.buttonColors(containerColor = CogSurfaceVariant),
                        modifier = Modifier
                            .width(220.dp)
                            .height(48.dp),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "ВЕРНУТЬСЯ В МЕНЮ",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                } else if (!engine.isPlaying) {
                    Button(
                        onClick = { engine.startRound() },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier
                            .width(230.dp)
                            .height(48.dp),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = when {
                                engine.nParam == 0 -> "СТАРТ РАЗМИНКИ"
                                engine.isAnyTutorial -> "СТАРТ ТРЕНИРОВКИ"
                                else -> "СТАРТ ${engine.nParam - 1}-ШАГ"
                            },
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.height(48.dp))
                }
            }
        }

        // ПРАВАЯ КОЛОНКА: Единственная зеленая кнопка "ДА"
        Box(
            modifier = Modifier
                .width(105.dp)
                .fillMaxHeight(),
            contentAlignment = Alignment.BottomCenter
        ) {
            if (engine.areButtonsVisible) {
                Button(
                    onClick = { engine.handleUserAnswer(true) },
                    colors = ButtonDefaults.buttonColors(containerColor = CogSuccessGreen),
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight(0.38f)
                        .padding(bottom = 12.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "ДА",
                        style = MaterialTheme.typography.titleMedium,
                        color = CogTextPrimary
                    )
                }
            }
        }
    }
}
