package com.test.nbackgame

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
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
    // Флаг отладочного интерфейса (окно контроля слева + кнопки быстрого выбора уровней)
    val showDebugControls = false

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

    val sideColumnWidth = if (showDebugControls) 145.dp else 105.dp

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
        // ЛЕВАЯ КОЛОНКА: Отладочное окно контроля (скрыто при showDebugControls = false)
        Box(
            modifier = Modifier
                .width(sideColumnWidth)
                .fillMaxHeight()
                .padding(vertical = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            if (showDebugControls && !engine.showInstructions) {
                NBackDebugControlPanel(logs = engine.debugTrialLogs)
            }
        }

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
                val isStep2Instruction = (engine.nParam == 3)
                val isStep3Instruction = (engine.nParam == 4)
                val hasVisualGuide = isStep0Instruction || isStep1Instruction || isStep2Instruction || isStep3Instruction

                Column(
                    modifier = Modifier.weight(1f, fill = false),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Панель быстрого переключения уровней (скрыта при showDebugControls = false)
                    if (showDebugControls) {
                        NBackLevelQuickSelector(
                            currentNParam = engine.nParam,
                            onSelectLevel = { engine.selectLevelForDebug(it) }
                        )
                    }

                    CogInstructionCard(
                        text = when {
                            engine.nParam == 0 -> TestInstructions.NBACK_CENTER_WARMUP
                            isStep0Instruction -> TestInstructions.NBACK_1BACK_TUTORIAL
                            isStep1Instruction -> TestInstructions.NBACK_1STEP_TUTORIAL_TOP
                            isStep2Instruction -> TestInstructions.NBACK_2STEP_TUTORIAL_TOP
                            isStep3Instruction -> TestInstructions.NBACK_3STEP_TUTORIAL_TOP
                            else -> TestInstructions.nbackMainLevel(engine.nParam)
                        },
                        maxWidth = if (hasVisualGuide) 720.dp else 580.dp,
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
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                            isStep2Instruction -> {
                                {
                                    TestInstructions.NBack2StepVisualGuide()
                                    Text(
                                        text = TestInstructions.NBACK_2STEP_TUTORIAL_BOTTOM,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = CogTextPrimary,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                            isStep3Instruction -> {
                                {
                                    TestInstructions.NBack3StepVisualGuide()
                                    Text(
                                        text = TestInstructions.NBACK_3STEP_TUTORIAL_BOTTOM,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = CogTextPrimary,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                            else -> null
                        }
                    )
                }
            } else {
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
                .width(sideColumnWidth)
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
@Composable
private fun NBackLevelQuickSelector(
    currentNParam: Int,
    onSelectLevel: (Int) -> Unit
) {
    val levels = listOf(
        0 to "ЦЕНТР",
        1 to "0-ШАГ",
        2 to "1-ШАГ",
        3 to "2-ШАГ",
        4 to "3-ШАГ"
    )
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        levels.forEach { (param, label) ->
            val isSelected = (currentNParam == param) || (param == 1 && currentNParam == NBackTutorialHelper.TUTORIAL_0STEP_PARAM)
            OutlinedButton(
                onClick = { onSelectLevel(param) },
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = if (isSelected) CogPrimaryBlue else CogSurface
                ),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                modifier = Modifier.height(34.dp),
                shape = RoundedCornerShape(6.dp)
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                    color = if (isSelected) CogTextPrimary else CogTextSecondary
                )
            }
        }
    }
}

@Composable
private fun NBackDebugControlPanel(
    logs: List<DebugTrialLog>
) {
    val listState = rememberLazyListState()
    LaunchedEffect(logs.size) {
        if (logs.isNotEmpty()) {
            listState.animateScrollToItem(logs.lastIndex)
        }
    }

    val latest = logs.lastOrNull()

    Card(
        colors = CardDefaults.cardColors(containerColor = CogSurface),
        modifier = Modifier
            .fillMaxSize()
            .border(1.dp, CogBorder, RoundedCornerShape(10.dp)),
        shape = RoundedCornerShape(10.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "КОНТРОЛЬ",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = CogLightBlue
            )
            Text(
                text = "1 2 3 / 4 5 6 / 7 8 9",
                style = MaterialTheme.typography.labelSmall,
                color = CogTextSecondary
            )

            Spacer(modifier = Modifier.height(6.dp))

            if (latest != null) {
                val badgeColor = if (latest.isTarget) CogSuccessGreen else CogDangerRed
                val actionLabel = when {
                    latest.isReference -> "ОПОРА (НЕ ЖАТЬ)"
                    latest.isTarget -> "ДА (НАЖАТЬ)"
                    else -> "НЕ НАЖИМАТЬ"
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(badgeColor.copy(alpha = 0.22f), RoundedCornerShape(8.dp))
                        .border(1.5.dp, badgeColor, RoundedCornerShape(8.dp))
                        .padding(vertical = 8.dp, horizontal = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "КВ. №${latest.squareNumber}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = badgeColor
                        )
                        Text(
                            text = actionLabel,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = badgeColor,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            HorizontalDivider(color = CogBorder)
            Spacer(modifier = Modifier.height(4.dp))

            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(logs) { item ->
                    val rowColor = if (item.isTarget) CogSuccessGreen else CogDangerRed
                    val statusTag = when {
                        item.isReference -> "ОПОРА"
                        item.isTarget -> "ДА"
                        else -> "НЕТ"
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(rowColor.copy(alpha = 0.14f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 3.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "#${item.trialNumber} → [${item.squareNumber}]",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = rowColor
                        )
                        Text(
                            text = statusTag,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = rowColor
                        )
                    }
                }
            }
        }
    }
}
