package com.test.nbackgame

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.test.nbackgame.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun VsmbtTestScreen(
    username: String,
    onNavigateToReport: (VsmbtResult) -> Unit,
    onBackToMenu: () -> Unit
) {
    val engine = remember { VsmbtEngine(username) }
    var isTestStarted by remember { mutableStateOf(false) }
    var completedResult by remember { mutableStateOf<VsmbtResult?>(null) }

    BackHandler(enabled = isTestStarted) { }

    val vsmbtColors = listOf(
        Color(0xFFE53935), Color(0xFF1E88E5), Color(0xFF43A047), Color(0xFFFDD835),
        Color(0xFF8E24AA), Color(0xFFFB8C00), Color(0xFF00ACC1), Color(0xFFF06292)
    )
    val vsmbtMonoColor = Color(0xFFD6D8DC)

    LaunchedEffect(isTestStarted, engine.isPlaying, engine.currentPhase, engine.currentRound) {
        if (!isTestStarted || !engine.isPlaying) return@LaunchedEffect

        when (engine.currentPhase) {
            VsmbtPhase.FIXATION -> {
                delay(500L)
                if (engine.isPlaying && engine.currentPhase == VsmbtPhase.FIXATION) {
                    engine.generateRoundData()
                    engine.currentPhase = VsmbtPhase.STUDY
                }
            }
            VsmbtPhase.STUDY -> {
                delay(2000L)
                if (engine.isPlaying && engine.currentPhase == VsmbtPhase.STUDY) {
                    engine.currentPhase = VsmbtPhase.RETENTION
                }
            }
            VsmbtPhase.RETENTION -> {
                delay(900L)
                if (engine.isPlaying && engine.currentPhase == VsmbtPhase.RETENTION) {
                    engine.startInputStage()
                }
            }
            VsmbtPhase.FEEDBACK -> {
                delay(if (engine.isDemoMode) 800L else 300L)
                if (engine.isPlaying && engine.currentPhase == VsmbtPhase.FEEDBACK) {
                    engine.currentPhase = VsmbtPhase.FIXATION
                }
            }
            else -> {}
        }
    }

    fun processUserDecision(pressedDifferent: Boolean) {
        val result = engine.handleUserAnswer(pressedDifferent)
        if (result != null) {
            PocketDatabase.saveStat(username, result)
            completedResult = result
        }
    }

    if (!isTestStarted) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(CogBackground)
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "ТЕСТ ПАРРА (PR / VSMBT)",
                    style = MaterialTheme.typography.titleLarge,
                    color = CogLightBlue
                )
                Button(
                    onClick = onBackToMenu,
                    colors = ButtonDefaults.buttonColors(containerColor = CogSurfaceVariant),
                    modifier = Modifier.height(40.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp)
                ) {
                    Text(
                        text = "В МЕНЮ",
                        style = MaterialTheme.typography.labelMedium,
                        color = CogTextPrimary
                    )
                }
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = CogSurface),
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxWidth()
                    .border(1.5.dp, CogBorder, RoundedCornerShape(14.dp))
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "ИНСТРУКЦИЯ:",
                        style = MaterialTheme.typography.titleMedium,
                        color = CogWarningAmber
                    )
                    Text(
                        text = TestInstructions.PARRA_MAIN_1,
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Text(
                        text = TestInstructions.PARRA_MAIN_2,
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Text(
                        text = TestInstructions.PARRA_MAIN_3,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }

            Button(
                onClick = {
                    completedResult = null
                    engine.startTest()
                    isTestStarted = true
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                modifier = Modifier
                    .widthIn(max = 320.dp)
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(
                    text = "НАЧАТЬ ТЕСТ ПАРРА",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
    else {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF222426))
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // КОМПАКТНОЕ ОКОШКО СЧЕТЧИКОВ (СЛЕВА СВЕРХУ)
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xCC181A1D)),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(top = 12.dp, start = 14.dp)
                    .border(1.dp, CogBorder, RoundedCornerShape(10.dp))
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "Hit: ${engine.trueHitsCount} | Miss: ${engine.missesCount}",
                        fontSize = 13.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = CogTextPrimary
                    )
                    Text(
                        text = "Alarm: ${engine.falseAlarmsCount} | CR: ${engine.correctRejectionsCount}",
                        fontSize = 13.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = CogTextPrimary
                    )
                }
            }

            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 12.dp, end = 16.dp)
                    .size(42.dp)
                    .background(Color(0xFF2C1616), shape = CircleShape)
                    .border(2.dp, CogDangerRed, CircleShape)
                    .clickable {
                        engine.isPlaying = false
                        completedResult = null
                        isTestStarted = false
                        onBackToMenu()
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Ø",
                    color = CogDangerRed,
                    style = MaterialTheme.typography.titleLarge
                )
            }

            if (completedResult == null &&
                engine.currentPhase != VsmbtPhase.INSTRUCTION &&
                engine.currentPhase != VsmbtPhase.ABORTED
            ) {
                Text(
                    text = engine.statusText,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (engine.isDemoMode) CogWarningAmber else CogSuccessGreen,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 18.dp, start = 200.dp, end = 64.dp),
                    textAlign = TextAlign.Center
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(
                        top = 60.dp,
                        bottom = if (completedResult == null && engine.currentPhase == VsmbtPhase.TEST_DISPLAY) 96.dp else 18.dp,
                        start = 16.dp,
                        end = 16.dp
                    ),
                contentAlignment = Alignment.Center
            ) {
                val finalResult = completedResult
                if (finalResult != null) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CogSurface),
                        modifier = Modifier
                            .widthIn(max = 520.dp)
                            .fillMaxWidth()
                            .border(1.5.dp, CogSuccessGreen, RoundedCornerShape(14.dp))
                    ) {
                        Column(
                            modifier = Modifier.padding(26.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Text(
                                text = "ТЕСТ ПАРРА ЗАВЕРШЕН",
                                style = MaterialTheme.typography.titleLarge,
                                color = CogSuccessGreen,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "Все 40 зачетных раундов пройдены и сохранены.\nНажмите кнопку ниже, чтобы открыть отчет.",
                                style = MaterialTheme.typography.bodyLarge,
                                textAlign = TextAlign.Center
                            )
                            Button(
                                onClick = {
                                    isTestStarted = false
                                    completedResult = null
                                    onNavigateToReport(finalResult)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = CogSuccessGreen),
                                modifier = Modifier
                                    .widthIn(max = 280.dp)
                                    .fillMaxWidth()
                                    .height(54.dp),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(
                                    text = "ПОКАЗАТЬ ОТЧЕТ",
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }
                }
                else {
                    when (engine.currentPhase) {
                        VsmbtPhase.INSTRUCTION -> {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = CogSurfaceVariant),
                                modifier = Modifier
                                    .widthIn(max = 580.dp)
                                    .fillMaxWidth()
                                    .border(1.5.dp, CogWarningAmber, RoundedCornerShape(14.dp))
                            ) {
                                Column(
                                    modifier = Modifier.padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    Text(
                                        text = engine.instructionTitle,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = CogWarningAmber,
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        text = engine.instructionBody,
                                        style = MaterialTheme.typography.bodyLarge,
                                        textAlign = TextAlign.Center
                                    )
                                    Button(
                                        onClick = { engine.confirmInstructionAndContinue() },
                                        colors = ButtonDefaults.buttonColors(containerColor = CogSuccessGreen),
                                        modifier = Modifier
                                            .widthIn(max = 280.dp)
                                            .fillMaxWidth()
                                            .height(52.dp),
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Text(
                                            text = engine.instructionButtonText,
                                            style = MaterialTheme.typography.labelLarge
                                        )
                                    }
                                }
                            }
                        }

                        VsmbtPhase.ABORTED -> {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = Color(0xFF2C1616)),
                                modifier = Modifier
                                    .widthIn(max = 560.dp)
                                    .fillMaxWidth()
                                    .border(1.5.dp, CogDangerRed, RoundedCornerShape(14.dp))
                            ) {
                                Column(
                                    modifier = Modifier.padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    Text(
                                        text = "ТЕСТ НЕ ПРОЙДЕН",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = CogDangerRed
                                    )
                                    Text(
                                        text = engine.abortReasonText,
                                        style = MaterialTheme.typography.bodyLarge,
                                        textAlign = TextAlign.Center
                                    )
                                    Button(
                                        onClick = {
                                            isTestStarted = false
                                            onBackToMenu()
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = CogSurfaceVariant),
                                        modifier = Modifier
                                            .widthIn(max = 280.dp)
                                            .fillMaxWidth()
                                            .height(52.dp),
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Text(
                                            text = "ВЕРНУТЬСЯ В МЕНЮ",
                                            style = MaterialTheme.typography.labelLarge
                                        )
                                    }
                                }
                            }
                        }
                        VsmbtPhase.FIXATION -> {
                            Canvas(modifier = Modifier.size(120.dp)) {
                                drawLine(
                                    CogTextSecondary,
                                    Offset(size.width / 2 - 20f, size.height / 2),
                                    Offset(size.width / 2 + 20f, size.height / 2),
                                    strokeWidth = 3.5f
                                )
                                drawLine(
                                    CogTextSecondary,
                                    Offset(size.width / 2, size.height / 2 - 20f),
                                    Offset(size.width / 2, size.height / 2 + 20f),
                                    strokeWidth = 3.5f
                                )
                            }
                        }

                        VsmbtPhase.STUDY, VsmbtPhase.TEST_DISPLAY -> {
                            val itemsToDraw = if (engine.currentPhase == VsmbtPhase.TEST_DISPLAY) {
                                engine.testItems
                            } else {
                                engine.currentItems
                            }

                            Box(
                                modifier = Modifier
                                    .sizeIn(maxWidth = 440.dp, maxHeight = 440.dp)
                                    .aspectRatio(1f)
                                    .background(CogSurfaceVariant, RoundedCornerShape(14.dp))
                                    .border(1.5.dp, CogBorder, RoundedCornerShape(14.dp))
                            ) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val cellWidth = size.width / 3f
                                    val cellHeight = size.height / 3f
                                    val radiusPx = minOf(cellWidth, cellHeight) * 0.34f
                                    itemsToDraw.forEach { item ->
                                        val row = item.gridPosition / 3
                                        val col = item.gridPosition % 3
                                        val shapeCenterX = cellWidth * col + cellWidth / 2f
                                        val shapeCenterY = cellHeight * row + cellHeight / 2f

                                        val path = Path()
                                        VsmbtShapeShapes.drawAttneaveShape(
                                            path = path,
                                            shapeId = item.shapeId,
                                            centerX = shapeCenterX,
                                            centerY = shapeCenterY,
                                            radius = radiusPx
                                        )

                                        val fillColor = if (engine.currentCondition == VsmbtCondition.SHAPE_ONLY) {
                                            vsmbtMonoColor
                                        } else {
                                            vsmbtColors[item.colorId % vsmbtColors.size]
                                        }

                                        drawPath(path = path, color = fillColor)
                                        drawPath(
                                            path = path,
                                            color = Color(0xFF141517),
                                            style = Stroke(width = 2.dp.toPx())
                                        )
                                    }
                                }
                            }
                        }

                        VsmbtPhase.FEEDBACK -> {
                            if (engine.isDemoMode) {
                                Text(
                                    text = engine.statusText,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = if (engine.statusText.startsWith("✅")) CogSuccessGreen else CogDangerRed,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        else -> {}
                    }
                }
            }

            if (completedResult == null && engine.currentPhase == VsmbtPhase.TEST_DISPLAY) {
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .widthIn(max = 600.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    Button(
                        onClick = { processUserDecision(pressedDifferent = false) },
                        colors = ButtonDefaults.buttonColors(containerColor = CogSurfaceVariant),
                        modifier = Modifier
                            .weight(1f)
                            .height(64.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "НЕ ИЗМЕНИЛИСЬ\n(Одинаково)",
                            style = MaterialTheme.typography.labelLarge,
                            textAlign = TextAlign.Center,
                            color = CogTextPrimary
                        )
                    }

                    Button(
                        onClick = { processUserDecision(pressedDifferent = true) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD84315)),
                        modifier = Modifier
                            .weight(1f)
                            .height(64.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "ИЗМЕНИЛИСЬ\n(Есть замена)",
                            style = MaterialTheme.typography.labelLarge,
                            textAlign = TextAlign.Center,
                            color = CogTextPrimary
                        )
                    }
                }
            }
        }
    }
}
