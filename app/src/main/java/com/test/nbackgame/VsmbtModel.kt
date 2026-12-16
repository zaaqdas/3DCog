package com.test.nbackgame

import androidx.compose.ui.graphics.Path
import java.util.Locale

enum class VsmbtCondition { SHAPE_ONLY, COLOR_ONLY, BINDING }
enum class VsmbtPhase { FIXATION, STUDY, RETENTION, TEST_DISPLAY, FEEDBACK, INSTRUCTION, ABORTED }
enum class VsmbtFieldType { GRID_3X3, CIRCLE_PARRA }
enum class VsmbtProtocolMode { STANDARD_3 }

data class VsmbtResult(
    val conditionName: String,
    val accuracyPct: Int,
    val hitRatePct: Int,
    val crRatePct: Int,
    val dPrimeScore: Float,
    val avgRtMs: Long,
    override val wrongClicks: Int,
    override val misses: Int,
    override val extraClicks: Int,
    val shapeErrors: Int,
    val colorErrors: Int
) : BaseTestResult {
    override val testTag: String get() = "[PR]"
    override val levelName: String get() = "Парра: $conditionName"
    override val mainMetric: String get() = "d':${String.format(Locale.US, "%.2f", dPrimeScore)}"
    val totalErrors: Int get() = extraClicks + shapeErrors + wrongClicks

    override fun toReportString(): String {
        val dStr = String.format(Locale.US, "%.2f", dPrimeScore)
        return "$conditionName ➔ d':$dStr|Точность:$accuracyPct%|Ошибок:$totalErrors|Ош.связки:$extraClicks|Ош.формы:$shapeErrors|Лож.тр:$wrongClicks|RT:${avgRtMs}мс"
    }
}

data class VsmbtItem(
    val shapeId: Int,
    val colorId: Int,
    val gridPosition: Int,
    val angleDegree: Float
)

object VsmbtShapeShapes {
    // Классический эталонный набор из 8 невербализуемых фигур Аттнева (протокол Parra VSMBT)
    fun drawAttneaveShape(path: Path, shapeId: Int, centerX: Float, centerY: Float, radius: Float) {
        when (shapeId % 8) {
            0 -> { // Парра Эталон №1: Асимметричный скос и нижний уступ
                path.moveTo(centerX - radius * 0.55f, centerY - radius * 0.92f)
                path.lineTo(centerX + radius * 0.38f, centerY - radius * 0.78f)
                path.lineTo(centerX + radius * 0.18f, centerY - radius * 0.15f)
                path.lineTo(centerX + radius * 0.94f, centerY - radius * 0.08f)
                path.lineTo(centerX + radius * 0.72f, centerY + radius * 0.75f)
                path.lineTo(centerX - radius * 0.12f, centerY + radius * 0.52f)
                path.lineTo(centerX - radius * 0.45f, centerY + radius * 0.95f)
                path.lineTo(centerX - radius * 0.92f, centerY + radius * 0.12f)
            }
            1 -> { // Парра Эталон №2: Диагональная трапеция с выемкой
                path.moveTo(centerX - radius * 0.85f, centerY - radius * 0.65f)
                path.lineTo(centerX - radius * 0.05f, centerY - radius * 0.95f)
                path.lineTo(centerX + radius * 0.88f, centerY - radius * 0.55f)
                path.lineTo(centerX + radius * 0.45f, centerY + radius * 0.05f)
                path.lineTo(centerX + radius * 0.82f, centerY + radius * 0.85f)
                path.lineTo(centerX - radius * 0.15f, centerY + radius * 0.92f)
                path.lineTo(centerX - radius * 0.35f, centerY + radius * 0.32f)
                path.lineTo(centerX - radius * 0.95f, centerY + radius * 0.25f)
            }
            2 -> { // Парра Эталон №3: Сдвинутый клин с тупым вырезом
                path.moveTo(centerX - radius * 0.18f, centerY - radius * 0.96f)
                path.lineTo(centerX + radius * 0.75f, centerY - radius * 0.68f)
                path.lineTo(centerX + radius * 0.95f, centerY + radius * 0.18f)
                path.lineTo(centerX + radius * 0.32f, centerY + radius * 0.38f)
                path.lineTo(centerX + radius * 0.48f, centerY + radius * 0.95f)
                path.lineTo(centerX - radius * 0.48f, centerY + radius * 0.82f)
                path.lineTo(centerX - radius * 0.88f, centerY + radius * 0.05f)
                path.lineTo(centerX - radius * 0.42f, centerY - radius * 0.35f)
            }
            3 -> { // Парра Эталон №4: Встречные углы без осей симметрии
                path.moveTo(centerX - radius * 0.92f, centerY - radius * 0.32f)
                path.lineTo(centerX - radius * 0.25f, centerY - radius * 0.88f)
                path.lineTo(centerX + radius * 0.42f, centerY - radius * 0.42f)
                path.lineTo(centerX + radius * 0.95f, centerY - radius * 0.72f)
                path.lineTo(centerX + radius * 0.78f, centerY + radius * 0.35f)
                path.lineTo(centerX + radius * 0.12f, centerY + radius * 0.95f)
                path.lineTo(centerX - radius * 0.55f, centerY + radius * 0.68f)
                path.lineTo(centerX - radius * 0.48f, centerY - radius * 0.02f)
            }
            4 -> { // Парра Эталон №5: Ступенчатый несимметричный 8-угольник
                path.moveTo(centerX - radius * 0.45f, centerY - radius * 0.95f)
                path.lineTo(centerX + radius * 0.28f, centerY - radius * 0.90f)
                path.lineTo(centerX + radius * 0.88f, centerY - radius * 0.25f)
                path.lineTo(centerX + radius * 0.35f, centerY + radius * 0.15f)
                path.lineTo(centerX + radius * 0.75f, centerY + radius * 0.82f)
                path.lineTo(centerX - radius * 0.08f, centerY + radius * 0.94f)
                path.lineTo(centerX - radius * 0.78f, centerY + radius * 0.48f)
                path.lineTo(centerX - radius * 0.65f, centerY - radius * 0.28f)
            }
            5 -> { // Парра Эталон №6: Косой пятибазовый контур с нишей
                path.moveTo(centerX - radius * 0.78f, centerY - radius * 0.82f)
                path.lineTo(centerX + radius * 0.15f, centerY - radius * 0.58f)
                path.lineTo(centerX + radius * 0.68f, centerY - radius * 0.92f)
                path.lineTo(centerX + radius * 0.94f, centerY - radius * 0.05f)
                path.lineTo(centerX + radius * 0.42f, centerY + radius * 0.88f)
                path.lineTo(centerX - radius * 0.25f, centerY + radius * 0.45f)
                path.lineTo(centerX - radius * 0.75f, centerY + radius * 0.85f)
                path.lineTo(centerX - radius * 0.92f, centerY - radius * 0.15f)
            }
            6 -> { // Парра Эталон №7: Наклонный блок с боковым уступом
                path.moveTo(centerX + radius * 0.08f, centerY - radius * 0.96f)
                path.lineTo(centerX + radius * 0.85f, centerY - radius * 0.48f)
                path.lineTo(centerX + radius * 0.52f, centerY + radius * 0.12f)
                path.lineTo(centerX + radius * 0.92f, centerY + radius * 0.68f)
                path.lineTo(centerX + radius * 0.05f, centerY + radius * 0.94f)
                path.lineTo(centerX - radius * 0.62f, centerY + radius * 0.62f)
                path.lineTo(centerX - radius * 0.94f, centerY - radius * 0.18f)
                path.lineTo(centerX - radius * 0.32f, centerY - radius * 0.52f)
            }
            else -> { // Парра Эталон №8: Сломанный ромбоид (без вербализации)
                path.moveTo(centerX - radius * 0.68f, centerY - radius * 0.88f)
                path.lineTo(centerX + radius * 0.22f, centerY - radius * 0.72f)
                path.lineTo(centerX + radius * 0.88f, centerY - radius * 0.78f)
                path.lineTo(centerX + radius * 0.65f, centerY + radius * 0.08f)
                path.lineTo(centerX + radius * 0.85f, centerY + radius * 0.85f)
                path.lineTo(centerX - radius * 0.05f, centerY + radius * 0.65f)
                path.lineTo(centerX - radius * 0.68f, centerY + radius * 0.92f)
                path.lineTo(centerX - radius * 0.90f, centerY + radius * 0.05f)
            }
        }
        path.close()
    }
}
