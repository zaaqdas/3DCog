package com.test.nbackgame

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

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
    override val testTag: String get() = "[NB]"
    override val levelName: String get() = "N-Back ($nLevel-ШАГ)"
    override val mainMetric: String get() = "d':${String.format("%.2f", dPrime)}"
    override fun toReportString(): String {
        return "$nLevel-ШАГ ➔ d':${String.format("%.2f", dPrime)} | Точность:$accuracyPct% | HR:$hrPct% | FA:$farPct% | RT:${avgRtMs}мс | CV:${String.format("%.2f", cvRt)} | ПР:$misses"
    }
}

@Composable
fun UnifiedReportScaffold(
    title: String,
    onCloseReport: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF141517))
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
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF23262B)),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .padding(vertical = 12.dp)
                    .border(1.dp, Color(0xFF3E434C), RoundedCornerShape(12.dp))
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    content = content
                )
            }

            Button(
                onClick = onCloseReport,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                modifier = Modifier
                    .widthIn(max = 420.dp)
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("ЗАКРЫТЬ ОТЧЕТ И ВЕРНУТЬСЯ В МЕНЮ", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
        }
    }
}

@Composable
fun ReportMetricRow(
    label: String,
    value: String,
    labelColor: Color = Color(0xFFD0D5DD),
    valueColor: Color = Color.White,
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
fun NBackReportScreen(result: NBackTestResult, onCloseReport: () -> Unit) {
    UnifiedReportScaffold(
        title = "ДИАГНОСТИЧЕСКИЙ ОТЧЕТ: СЕТКА N-BACK",
        onCloseReport = onCloseReport
    ) {
        ReportMetricRow("Пройденный уровень:", "${result.nLevel}-ШАГ", valueColor = Color.White, isHighlighted = true)
        ReportMetricRow("Индекс чувствительности (d'):", String.format("%.2f", result.dPrime), labelColor = Color(0xFF69F0AE), valueColor = Color(0xFF69F0AE), isHighlighted = true)
        ReportMetricRow("Общая точность:", "${result.accuracyPct}%", labelColor = Color(0xFFFFCA28), valueColor = Color(0xFFFFCA28), isHighlighted = true)
        ReportMetricRow("Попадания (HR) / Ложные (FA):", "${result.hrPct}% / ${result.farPct}%")
        ReportMetricRow("Среднее время реакции (RT):", "${result.avgRtMs} мс")
        ReportMetricRow("Стабильность темпа (CV):", String.format("%.2f", result.cvRt))

        HorizontalDivider(color = Color(0xFF474D57), thickness = 1.dp, modifier = Modifier.padding(vertical = 4.dp))
        Text("Профиль ошибок:", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFF8A80))

        ReportMetricRow("Пропуски целей (Misses):", "${result.misses}", valueColor = if (result.misses > 0) Color(0xFFFF5252) else Color.White)
        ReportMetricRow("Ложные нажатия (FA):", "${result.wrongClicks}", valueColor = if (result.wrongClicks > 0) Color(0xFFFFD54F) else Color.White)
    }
}
@Composable
fun CorsiReportScreen(result: CorsiTestResult, onCloseReport: () -> Unit) {
    UnifiedReportScaffold(
        title = "ДИАГНОСТИЧЕСКИЙ ОТЧЕТ: ТЕСТ КОРСИ",
        onCloseReport = onCloseReport
    ) {
        ReportMetricRow("Режим тестирования:", if (result.isDirectMode) "ПРЯМОЙ" else "ОБРАТНЫЙ", isHighlighted = true)
        ReportMetricRow("Макс. длина блока (Span):", "${result.maxSpan}", labelColor = Color(0xFF69F0AE), valueColor = Color(0xFF69F0AE), isHighlighted = true)
        ReportMetricRow("Интегральный балл Кессельса:", "${result.kesselsScore}", labelColor = Color(0xFFFFCA28), valueColor = Color(0xFFFFCA28), isHighlighted = true)
        ReportMetricRow("Успешных цепочек (Total Correct):", "${result.totalCorrect}")
        ReportMetricRow("Среднее время поиска (RT):", "${result.avgRtMs} мс")

        HorizontalDivider(color = Color(0xFF474D57), thickness = 1.dp, modifier = Modifier.padding(vertical = 4.dp))
        Text("Профиль качественных дефицитов:", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFF8A80))

        ReportMetricRow("Персеверации (повторы кубика):", "${result.extraClicks}", valueColor = if (result.extraClicks > 0) Color(0xFFFF5252) else Color.White)
        ReportMetricRow("Пропуски элементов (Omissions):", "${result.misses}", valueColor = if (result.misses > 0) Color(0xFFFF5252) else Color.White)
        ReportMetricRow("Нарушения порядка цепочки:", "${result.orderErrors}", valueColor = if (result.orderErrors > 0) Color(0xFFFFD54F) else Color.White)
    }
}

@Composable
fun VsmbtReportScreen(result: VsmbtResult, onCloseReport: () -> Unit) {
    val totalErrors = result.extraClicks + result.shapeErrors + result.wrongClicks

    UnifiedReportScaffold(
        title = "ДИАГНОСТИЧЕСКИЙ ОТЧЕТ: ТЕСТ ПАРРА",
        onCloseReport = onCloseReport
    ) {
        ReportMetricRow("Протокол:", result.conditionName, isHighlighted = true)
        ReportMetricRow("Чувствительность (d-prime):", String.format("%.2f", result.dPrimeScore), labelColor = Color(0xFF69F0AE), valueColor = Color(0xFF69F0AE), isHighlighted = true)
        ReportMetricRow("Общая точность:", "${result.accuracyPct}%", labelColor = Color(0xFFFFCA28), valueColor = Color(0xFFFFCA28), isHighlighted = true)
        ReportMetricRow("Попадания (HR) / Отклонения (CR):", "${result.hitRatePct}% / ${result.crRatePct}%")
        ReportMetricRow("Среднее время реакции (RT):", "${result.avgRtMs} мс")

        HorizontalDivider(color = Color(0xFF474D57), thickness = 1.dp, modifier = Modifier.padding(vertical = 4.dp))
        Text("Профиль ошибок:", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFF8A80))

        ReportMetricRow(
            label = "Всего ошибок (из 40 раундов):",
            value = "$totalErrors",
            labelColor = Color.White,
            valueColor = if (totalErrors > 0) Color(0xFFFF5252) else Color(0xFF69F0AE),
            isHighlighted = true
        )
        ReportMetricRow("Ошибки связывания (форма + цвет):", "${result.extraClicks}", valueColor = if (result.extraClicks > 0) Color(0xFFFF5252) else Color.White)
        ReportMetricRow("Ошибки формы (блок монохром):", "${result.shapeErrors}", valueColor = if (result.shapeErrors > 0) Color(0xFFFF5252) else Color.White)
        ReportMetricRow("Ложные тревоги (FA):", "${result.wrongClicks}", valueColor = if (result.wrongClicks > 0) Color(0xFFFFD54F) else Color.White)
    }
}
