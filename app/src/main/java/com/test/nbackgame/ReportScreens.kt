package com.test.nbackgame

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.test.nbackgame.ui.theme.*
import java.util.Locale

data class NBackTestResult(
    val nLevel: Int,
    val dPrime: Float,
    val accuracyPct: Int,
    val hrPct: Int,
    val farPct: Int,
    val avgRtMs: Long,
    val cvRt: Float,
    override val wrongClicks: Int,
    override val misses: Int,
    override val extraClicks: Int = 0
) : BaseTestResult {
    private val displayStep: Int get() = (nLevel - 1).coerceAtLeast(0)
    override val testTag: String get() = "[NB]"
    override val levelName: String get() = "N-Back ($displayStep-ШАГ)"
    override val mainMetric: String get() = "d':${String.format(Locale.US, "%.2f", dPrime)}"
    override fun toReportString(): String {
        val dStr = String.format(Locale.US, "%.2f", dPrime)
        val cvStr = String.format(Locale.US, "%.2f", cvRt)
        return "$displayStep-ШАГ ➔ d':$dStr | Точность:$accuracyPct% | HR:$hrPct% | FA:$farPct% | RT:${avgRtMs}мс | CV:$cvStr | ПР:$misses"
    }
}

@Composable
fun UnifiedReportScaffold(
    title: String,
    onCloseReport: () -> Unit,
    bottomAction: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CogBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxHeight(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = CogLightBlue
            )

            Card(
                colors = CardDefaults.cardColors(containerColor = CogSurface),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .padding(vertical = 12.dp)
                    .border(1.dp, CogBorder, RoundedCornerShape(12.dp))
            ) {
                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    content = content
                )
            }

            if (bottomAction != null) {
                bottomAction()
            } else {
                Button(
                    onClick = onCloseReport,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier
                        .widthIn(max = 420.dp)
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "ЗАКРЫТЬ ОТЧЕТ И ВЕРНУТЬСЯ В МЕНЮ",
                        style = MaterialTheme.typography.labelLarge,
                        color = CogTextPrimary
                    )
                }
            }
        }
    }
}

@Composable
fun ReportMetricRow(
    label: String,
    value: String,
    labelColor: Color = CogTextSecondary,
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
            fontSize = if (isHighlighted) 17.sp else 16.sp,
            fontWeight = if (isHighlighted) FontWeight.Bold else FontWeight.Normal,
            color = labelColor
        )
        Text(
            text = value,
            fontSize = if (isHighlighted) 20.sp else 17.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            color = valueColor
        )
    }
}
@Composable
fun NBackReportScreen(
    result: NBackTestResult,
    onContinueNextLevel: ((Int) -> Unit)? = null,
    onBackToMenu: () -> Unit
) {
    val displayStep = (result.nLevel - 1).coerceAtLeast(0)
    val canAdvance = (result.dPrime >= 2.0f) && (result.nLevel < 4) && (onContinueNextLevel != null)

    UnifiedReportScaffold(
        title = "ОТЧЕТ ПО ТЕСТУ N-BACK ($displayStep-ШАГ)",
        onCloseReport = onBackToMenu,
        bottomAction = {
            if (canAdvance) {
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Button(
                        onClick = onBackToMenu,
                        colors = ButtonDefaults.buttonColors(containerColor = CogSurfaceVariant),
                        modifier = Modifier
                            .width(200.dp)
                            .height(50.dp),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("В МЕНЮ", style = MaterialTheme.typography.labelLarge, color = CogTextPrimary)
                    }

                    Button(
                        onClick = { onContinueNextLevel!!.invoke(result.nLevel + 1) },
                        colors = ButtonDefaults.buttonColors(containerColor = CogSuccessGreen),
                        modifier = Modifier
                            .width(280.dp)
                            .height(50.dp),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("ПЕРЕЙТИ НА СЛЕДУЮЩИЙ УРОВЕНЬ", style = MaterialTheme.typography.labelLarge, color = CogTextPrimary)
                    }
                }
            } else {
                Button(
                    onClick = onBackToMenu,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier
                        .width(260.dp)
                        .height(50.dp),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("ВЕРНУТЬСЯ В МЕНЮ", style = MaterialTheme.typography.labelLarge, color = CogTextPrimary)
                }
            }
        }
    ) {
        ReportMetricRow("Пройденный уровень:", "$displayStep-ШАГ", labelColor = CogTextPrimary, valueColor = CogTextPrimary, isHighlighted = true)
        HorizontalDivider(color = CogBorder)
        ReportMetricRow(
            label = "Индекс чувствительности (d'):",
            value = String.format(Locale.US, "%.2f", result.dPrime),
            labelColor = if (result.dPrime >= 2.0f) CogSuccessGreen else CogWarningAmber,
            valueColor = if (result.dPrime >= 2.0f) CogSuccessGreen else CogWarningAmber,
            isHighlighted = true
        )
        ReportMetricRow("Общая точность:", "${result.accuracyPct}%", valueColor = CogTextPrimary)
        ReportMetricRow("Попадания (HR) / Ложные тревоги (FA):", "${result.hrPct}% / ${result.farPct}%")
        ReportMetricRow("Среднее время реакции (RT):", "${result.avgRtMs} мс", valueColor = CogLightBlue)
        ReportMetricRow("Вариативность реакции (CV):", String.format(Locale.US, "%.2f", result.cvRt))
        ReportMetricRow(
            label = "Ошибки / Пропуски цели:",
            value = "${result.wrongClicks} / ${result.misses}",
            valueColor = if ((result.wrongClicks + result.misses) > 0) CogDangerRed else CogSuccessGreen
        )
    }
}

@Composable
fun CorsiReportScreen(result: CorsiTestResult, onCloseReport: () -> Unit) {
    UnifiedReportScaffold(
        title = "ДИАГНОСТИЧЕСКИЙ ОТЧЕТ: ТЕСТ КОРСИ",
        onCloseReport = onCloseReport
    ) {
        ReportMetricRow(
            label = "Режим тестирования:",
            value = if (result.isDirectMode) "ПРЯМОЙ" else "ОБРАТНЫЙ",
            labelColor = CogTextPrimary,
            isHighlighted = true
        )
        ReportMetricRow(
            label = "Макс. длина блока (Span):",
            value = "${result.maxSpan}",
            labelColor = CogSuccessGreen,
            valueColor = CogSuccessGreen,
            isHighlighted = true
        )
        ReportMetricRow(
            label = "Интегральный балл Кессельса:",
            value = "${result.kesselsScore}",
            labelColor = CogWarningAmber,
            valueColor = CogWarningAmber,
            isHighlighted = true
        )
        ReportMetricRow("Успешных цепочек (Total Correct):", "${result.totalCorrect}")
        ReportMetricRow("Среднее время поиска (RT):", "${result.avgRtMs} мс", valueColor = CogLightBlue)

        HorizontalDivider(color = CogBorder, thickness = 1.dp, modifier = Modifier.padding(vertical = 4.dp))
        Text("Профиль качественных дефицитов:", style = MaterialTheme.typography.titleMedium, color = CogDangerRed)

        ReportMetricRow(
            label = "Персеверации (повторы кубика):",
            value = "${result.extraClicks}",
            valueColor = if (result.extraClicks > 0) CogDangerRed else CogTextPrimary
        )
        ReportMetricRow(
            label = "Пропуски элементов (Omissions):",
            value = "${result.misses}",
            valueColor = if (result.misses > 0) CogDangerRed else CogTextPrimary
        )
        ReportMetricRow(
            label = "Нарушения порядка цепочки:",
            value = "${result.orderErrors}",
            valueColor = if (result.orderErrors > 0) CogWarningAmber else CogTextPrimary
        )
    }
}

@Composable
fun VsmbtReportScreen(result: VsmbtResult, onCloseReport: () -> Unit) {
    val totalErrors = result.extraClicks + result.shapeErrors + result.wrongClicks

    UnifiedReportScaffold(
        title = "ДИАГНОСТИЧЕСКИЙ ОТЧЕТ: ТЕСТ ПАРРА",
        onCloseReport = onCloseReport
    ) {
        ReportMetricRow(
            label = "Протокол:",
            value = result.conditionName,
            labelColor = CogTextPrimary,
            isHighlighted = true
        )
        ReportMetricRow(
            label = "Чувствительность (d-prime):",
            value = String.format(Locale.US, "%.2f", result.dPrimeScore),
            labelColor = CogSuccessGreen,
            valueColor = CogSuccessGreen,
            isHighlighted = true
        )
        ReportMetricRow(
            label = "Общая точность:",
            value = "${result.accuracyPct}%",
            labelColor = CogWarningAmber,
            valueColor = CogWarningAmber,
            isHighlighted = true
        )
        ReportMetricRow("Попадания (HR) / Отклонения (CR):", "${result.hitRatePct}% / ${result.crRatePct}%")
        ReportMetricRow("Среднее время реакции (RT):", "${result.avgRtMs} мс", valueColor = CogLightBlue)

        HorizontalDivider(color = CogBorder, thickness = 1.dp, modifier = Modifier.padding(vertical = 4.dp))
        Text("Профиль ошибок:", style = MaterialTheme.typography.titleMedium, color = CogDangerRed)

        ReportMetricRow(
            label = "Всего ошибок (из 40 раундов):",
            value = "$totalErrors",
            labelColor = CogTextPrimary,
            valueColor = if (totalErrors > 0) CogDangerRed else CogSuccessGreen,
            isHighlighted = true
        )
        ReportMetricRow(
            label = "Ошибки связывания (форма + цвет):",
            value = "${result.extraClicks}",
            valueColor = if (result.extraClicks > 0) CogDangerRed else CogTextPrimary
        )
        ReportMetricRow(
            label = "Ошибки формы (блок монохром):",
            value = "${result.shapeErrors}",
            valueColor = if (result.shapeErrors > 0) CogDangerRed else CogTextPrimary
        )
        ReportMetricRow(
            label = "Ложные тревоги (FA):",
            value = "${result.wrongClicks}",
            valueColor = if (result.wrongClicks > 0) CogWarningAmber else CogTextPrimary
        )
    }
}
