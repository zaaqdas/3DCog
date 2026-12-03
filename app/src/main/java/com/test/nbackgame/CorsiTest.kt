package com.test.nbackgame

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.test.nbackgame.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class AdaptiveCorsiBlock(val id: Int, val relativeX: Float, val relativeY: Float)

@Composable
fun CorsiTestScreen(username: String, onNavigateToReport: (CorsiTestResult) -> Unit, onBackToMenu: () -> Unit) {
    val engine = remember { CorsiEngine(username) }
    val coroutineScope = rememberCoroutineScope()

    var activeBlockId by remember { mutableStateOf<Int?>(null) }
    var tappedBlockId by remember { mutableStateOf<Int?>(null) }
    var isAllowInput by remember { mutableStateOf(false) }
    var roundSequenceTrigger by remember { mutableIntStateOf(0) }
    var inputTimeoutTrigger by remember { mutableIntStateOf(0) }
    var statusLabel by remember { mutableStateOf("") }

    var isTestStarted by remember { mutableStateOf(false) }
    var isBackwardModeSelected by remember { mutableStateOf(false) }
    BackHandler(enabled = isTestStarted) { }

    val adaptiveBlocks = remember {
        listOf(
            AdaptiveCorsiBlock(0, 0.05f, 0.05f), AdaptiveCorsiBlock(1, 0.35f, 0.18f), AdaptiveCorsiBlock(2, 0.78f, 0.08f),
            AdaptiveCorsiBlock(3, 0.22f, 0.42f), AdaptiveCorsiBlock(4, 0.52f, 0.36f), AdaptiveCorsiBlock(5, 0.88f, 0.52f),
            AdaptiveCorsiBlock(6, 0.03f, 0.82f), AdaptiveCorsiBlock(7, 0.38f, 0.88f), AdaptiveCorsiBlock(8, 0.72f, 0.76f)
        )
    }

    // Корутина демонстрации цепочки
    LaunchedEffect(isTestStarted, roundSequenceTrigger) {
        if (!isTestStarted) return@LaunchedEffect

        isAllowInput = false
        activeBlockId = null
        tappedBlockId = null
        engine.generateNewSequence()
        statusLabel = "${engine.statusText} (Длина: ${engine.currentLength}, Попытка: ${engine.attemptNumber}/2)"

        delay(900L)

        for (blockId in engine.targetSequence) {
            activeBlockId = blockId
            delay(800L)
            activeBlockId = null
            delay(400L)
        }

        engine.startInputStage()
        statusLabel = "${engine.statusText} (Длина: ${engine.currentLength}, Попытка: ${engine.attemptNumber}/2)"
        inputTimeoutTrigger++
        isAllowInput = true
    }

    // Классический 5-секундный таймаут бездействия на каждый шаг ввода
    LaunchedEffect(isTestStarted, isAllowInput, inputTimeoutTrigger) {
        if (!isTestStarted || !isAllowInput) return@LaunchedEffect

        delay(5000L)
        if (isTestStarted && isAllowInput) {
            isAllowInput = false
            tappedBlockId = null
            val finalResult = engine.handleInputTimeout()
            statusLabel = "${engine.statusText} (Длина: ${engine.currentLength}, Попытка: ${engine.attemptNumber}/2)"

            coroutineScope.launch {
                delay(650L)
                if (finalResult != null) {
                    isTestStarted = false
                    PocketDatabase.saveStat(username, finalResult)
                    onNavigateToReport(finalResult)
                } else if (isTestStarted) {
                    roundSequenceTrigger++
                }
            }
        }
    }

    // Корутина голубой вспышки при нажатии пальцем
    LaunchedEffect(tappedBlockId) {
        if (tappedBlockId != null) {
            delay(250L)
            tappedBlockId = null
        }
    }

    if (!isTestStarted) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(CogSurface)
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxHeight(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "ТЕСТ КОРСИ: НАСТРОЙКА И ПРАВИЛА",
                        style = MaterialTheme.typography.titleMedium,
                        color = CogTextPrimary
                    )
                    Button(
                        onClick = onBackToMenu,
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

                Card(
                    colors = CardDefaults.cardColors(containerColor = CogSurfaceVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .padding(vertical = 10.dp)
                        .border(1.dp, CogBorder, RoundedCornerShape(10.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "ИНСТРУКЦИЯ К ТЕСТУ:",
                            style = MaterialTheme.typography.titleMedium,
                            color = CogWarningAmber
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (isBackwardModeSelected) {
                                TestInstructions.CORSI_BACKWARD
                            } else {
                                TestInstructions.CORSI_DIRECT
                            },
                            style = MaterialTheme.typography.bodyLarge,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(14.dp))
                        HorizontalDivider(color = CogBorder, thickness = 1.dp, modifier = Modifier.width(200.dp))
                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "РЕЖИМ ТЕСТИРОВАНИЯ:",
                            style = MaterialTheme.typography.labelMedium,
                            color = CogTextMuted
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            RadioButton(
                                selected = !isBackwardModeSelected,
                                onClick = { isBackwardModeSelected = false }
                            )
                            Text(
                                text = "Прямой порядок",
                                style = MaterialTheme.typography.bodyMedium,
                                color = CogTextPrimary,
                                modifier = Modifier.clickable { isBackwardModeSelected = false }
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                            RadioButton(
                                selected = isBackwardModeSelected,
                                onClick = { isBackwardModeSelected = true }
                            )
                            Text(
                                text = "Обратный порядок",
                                style = MaterialTheme.typography.bodyMedium,
                                color = CogTextPrimary,
                                modifier = Modifier.clickable { isBackwardModeSelected = true }
                            )
                        }
                    }
                }

                Button(
                    onClick = {
                        engine.startTest(isBackwardModeSelected)
                        roundSequenceTrigger = 0
                        isTestStarted = true
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier
                        .widthIn(max = 360.dp)
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "СТАРТ ОБСЛЕДОВАНИЯ",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
    else {
        fun handleUserTap(blockId: Int) {
            if (!isAllowInput) return

            tappedBlockId = blockId
            inputTimeoutTrigger++
            val finalResult = engine.handleBlockClick(blockId)
            statusLabel = "${engine.statusText} (Длина: ${engine.currentLength}, Попытка: ${engine.attemptNumber}/2)"

            if (finalResult != null || engine.userSequence.isEmpty()) {
                isAllowInput = false
                coroutineScope.launch {
                    delay(450L)
                    tappedBlockId = null
                    if (finalResult != null) {
                        isTestStarted = false
                        PocketDatabase.saveStat(username, finalResult)
                        onNavigateToReport(finalResult)
                    } else if (isTestStarted) {
                        roundSequenceTrigger++
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
                    .align(Alignment.TopCenter),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = statusLabel,
                    color = if (isAllowInput) CogSuccessGreen else CogTextSecondary,
                    style = MaterialTheme.typography.bodyMedium
                )

                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .background(Color(0xFF2C1616), shape = CircleShape)
                        .border(2.dp, CogDangerRed, CircleShape)
                        .clickable {
                            engine.isPlaying = false
                            isAllowInput = false
                            isTestStarted = false
                            onBackToMenu()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Ø",
                        color = CogDangerRed,
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 24.dp, end = 24.dp, top = 58.dp, bottom = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                val blockSize = (minOf(maxWidth, maxHeight) * 0.14f).coerceIn(48.dp, 86.dp)
                val usableWidth = (maxWidth - blockSize).coerceAtLeast(1.dp)
                val usableHeight = (maxHeight - blockSize).coerceAtLeast(1.dp)

                Box(modifier = Modifier.fillMaxSize()) {
                    adaptiveBlocks.forEach { block ->
                        val posX = usableWidth * block.relativeX
                        val posY = usableHeight * block.relativeY

                        val blockColor = when {
                            activeBlockId == block.id -> CogSuccessGreen
                            tappedBlockId == block.id -> CogPrimaryBlue
                            else -> CogTextPrimary
                        }

                        Box(
                            modifier = Modifier
                                .offset(x = posX, y = posY)
                                .size(blockSize)
                                .background(blockColor, shape = RoundedCornerShape(4.dp))
                                .clickable(enabled = isAllowInput) { handleUserTap(block.id) }
                        )
                    }
                }
            }
        }
    }
}
