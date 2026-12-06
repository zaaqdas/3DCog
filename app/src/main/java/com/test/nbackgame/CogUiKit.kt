package com.test.nbackgame

import android.app.Activity
import android.view.WindowManager
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.test.nbackgame.ui.theme.*

// 1. Защита от засыпания экрана планшета во время активного теста
@Composable
fun CogKeepScreenOn(keepOn: Boolean) {
    val context = LocalContext.current
    DisposableEffect(keepOn) {
        val window = (context as? Activity)?.window
        if (keepOn) {
            window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }
}

// 2. Единая верхняя шапка для всех экранов тестов
@Composable
fun CogTestTopBar(
    title: String,
    onBackToMenu: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = CogPrimaryBlue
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
}

// 3. Единая красная круглая кнопка выхода (Ø)
@Composable
fun CogExitCircleButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(40.dp)
            .background(Color(0xFF2C1616), shape = CircleShape)
            .border(2.dp, CogDangerRed, CircleShape)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "Ø",
            color = CogDangerRed,
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center,
            modifier = Modifier.offset(y = (-1).dp)
        )
    }
}

// 4. Универсальная карточка инструкции с автопрокруткой и поддержкой графических схем
@Composable
fun CogInstructionCard(
    text: String,
    modifier: Modifier = Modifier,
    title: String = "ИНСТРУКЦИЯ:",
    maxWidth: Dp = 600.dp,
    extraContent: (@Composable ColumnScope.() -> Unit)? = null
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = CogSurface),
        modifier = modifier
            .widthIn(max = maxWidth)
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
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = CogWarningAmber
            )
            Text(
                text = text,
                style = MaterialTheme.typography.bodyLarge,
                color = CogTextPrimary,
                textAlign = TextAlign.Center
            )
            if (extraContent != null) {
                extraContent()
            }
        }
    }
}

// 5. Единая карточка при прерывании теста (не пройдена разминка)
@Composable
fun CogAbortedCard(
    message: String,
    modifier: Modifier = Modifier,
    title: String = "ТЕСТ НЕ ПРОЙДЕН"
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF2C1616)),
        modifier = modifier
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
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = CogDangerRed
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = CogTextPrimary,
                textAlign = TextAlign.Center
            )
        }
    }
}

// 6. Единая строка метрики для экранов отчетов и итогов
@Composable
fun CogMetricRow(
    label: String,
    value: String,
    valueColor: Color = CogTextPrimary,
    isHighlighted: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = CogTextSecondary
        )
        Text(
            text = value,
            style = if (isHighlighted) {
                MaterialTheme.typography.titleMedium
            } else {
                MaterialTheme.typography.bodyMedium
            },
            fontWeight = FontWeight.Bold,
            color = valueColor
        )
    }
}


