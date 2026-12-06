package com.test.nbackgame

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.test.nbackgame.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun SpatialNBackScreen(
    username: String,
    engine: NBackEngine = remember { NBackEngine(username) },
    onNavigateToReport: (NBackTestResult) -> Unit,
    onBackToMenu: () -> Unit
) {
    BackHandler(enabled = engine.isPlaying) { }
    CogKeepScreenOn(keepOn = engine.isPlaying)

    LaunchedEffect(engine.isPlaying) {
        if (!engine.isPlaying) return@LaunchedEffect

        engine.prepareBlock()
        delay(1200L)

        while (engine.currentTrial < engine.totalTrials) {
            engine.generateNextTrial()
            delay(500L)

            engine.hideStimulus()
            delay(2000L)

            engine.finalizeCurrentTrial()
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

        // ЦЕНТРАЛЬНАЯ КОЛОНКА: Инструкция, Сетка 3х3, Итоги тренинга или Прерывание
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .padding(horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            CogTestTopBar(
                title = when {
                    engine.nParam == 0 -> "ПРОБНЫЙ (ЦЕНТР)"
                    engine.isTutorial0Step -> "ТРЕНИНГ: 0-ШАГ (6 ОЦЕНОЧНЫХ ХОДОВ)"
                    else -> "УРОВЕНЬ: ${engine.nParam - 1}-ШАГ"
                },
                onBackToMenu = {
                    engine.isPlaying = false
                    onBackToMenu()
                }
            )

            if (engine.isAborted) {
                CogAbortedCard(message = engine.feedbackMessage)
            } else if (engine.showTrainingSummary) {
                val totalCorrect = engine.hitsCount + engine.correctRejsCount
                val isPassed = totalCorrect >= 5
                Card(
                    colors = CardDefaults.cardColors(containerColor = CogSurface),
                    modifier = Modifier
                        .widthIn(max = 560.dp)
                        .fillMaxWidth()
                        .border(
                            width = 1.5.dp,
                            color = if (isPassed) CogSuccessGreen else CogWarningAmber,
                            shape = RoundedCornerShape(12.dp)
                        )
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "РЕЗУЛЬТАТЫ ТРЕНИНГА (0-ШАГ)",
                            style = MaterialTheme.typography.titleLarge,
                            color = CogLightBlue
                        )
                        HorizontalDivider(color = CogBorder)
                        Text(
                            text = "Верных ответов: $totalCorrect из 6",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (isPassed) CogSuccessGreen else CogWarningAmber
                        )
                        Text(
                            text = if (isPassed) {
                                "✅ Тренинг пройден успешно (допускается не более 1 ошибки)."
                            } else {
                                "⚠️ Для уверенного старта нужно минимум 5 из 6. Рекомендуем повторить тренинг."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (isPassed) CogSuccessGreen else CogWarningAmber,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Попадания (ДА вовремя): ${engine.hitsCount} из 2",
                            style = MaterialTheme.typography.bodyMedium,
                            color = CogTextPrimary
                        )
                        Text(
                            text = "Пропуски цели: ${engine.missesCount} | Ложные нажатия: ${engine.falseAlarmsCount}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = CogTextSecondary
                        )
                        if (engine.avgTrainingRtMs > 0L) {
                            Text(
                                text = "Среднее время реакции: ${engine.avgTrainingRtMs} мс",
                                style = MaterialTheme.typography.bodyMedium,
                                color = CogTextSecondary
                            )
                        }
                    }
                }
            } else if (engine.showInstructions) {
                val isStep0Instruction = (engine.nParam == 1 || engine.isTutorial0Step)
                val isStep1Instruction = (engine.nParam == 2)
                CogInstructionCard(
                    text = when {
                        engine.nParam == 0 -> TestInstructions.NBACK_CENTER_WARMUP
                        isStep0Instruction -> TestInstructions.NBACK_1BACK_TUTORIAL
                        isStep1Instruction -> TestInstructions.NBACK_1STEP_TUTORIAL_TOP
                        else -> TestInstructions.nbackMainLevel(engine.nParam)
                    },
                    maxWidth = if (isStep0Instruction || isStep1Instruction) 720.dp else 580.dp,
                    modifier = Modifier.weight(1f, fill = false),
                    extraContent = when {
                        isStep0Instruction -> {
                            { TestInstructions.NBack0StepVisualGuide() }
                        }
                        isStep1Instruction -> {
                            {
                                TestInstructions.NBack1StepVisualGuide()
                                Text(
                                    text = TestInstructions.NBACK_1STEP_TUTORIAL_BOTTOM,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = CogTextPrimary,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                            }
                        }
                        else -> null
                    }
                )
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
                if (!engine.isAborted && !engine.showTrainingSummary) {
                    val isLargeFeedback = engine.isTutorial0Step &&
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

                when {
                    engine.isAborted -> {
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
                    }
                    engine.showTrainingSummary -> {
                        Button(
                            onClick = { engine.returnFromTrainingToInstruction() },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            modifier = Modifier
                                .width(260.dp)
                                .height(48.dp),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "НАЗАД К ИНСТРУКЦИИ",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                    !engine.isPlaying && (engine.nParam == 1 || engine.isTutorial0Step) -> {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Button(
                                onClick = { engine.start0StepTraining() },
                                colors = ButtonDefaults.buttonColors(containerColor = CogSurfaceVariant),
                                modifier = Modifier
                                    .width(190.dp)
                                    .height(48.dp)
                                    .border(1.dp, CogPrimaryBlue, RoundedCornerShape(8.dp)),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "ТРЕНИНГ",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = CogLightBlue
                                )
                            }

                            Button(
                                onClick = { engine.start0StepMainTest() },
                                colors = ButtonDefaults.buttonColors(containerColor = CogSuccessGreen),
                                modifier = Modifier
                                    .width(190.dp)
                                    .height(48.dp),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "ТЕСТ",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = CogTextPrimary
                                )
                            }
                        }
                    }
                    !engine.isPlaying -> {
                        Button(
                            onClick = { engine.startRound() },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            modifier = Modifier
                                .width(230.dp)
                                .height(48.dp),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = when (engine.nParam) {
                                    0 -> "СТАРТ РАЗМИНКИ"
                                    else -> "СТАРТ ${engine.nParam - 1}-ШАГ"
                                },
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                    else -> {
                        Spacer(modifier = Modifier.height(48.dp))
                    }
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
