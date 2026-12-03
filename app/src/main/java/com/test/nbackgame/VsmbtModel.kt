package com.test.nbackgame

import androidx.compose.ui.graphics.Path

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
    override val mainMetric: String get() = "d':${String.format("%.2f", dPrimeScore)}"
    val totalErrors: Int get() = extraClicks + shapeErrors + wrongClicks

    override fun toReportString(): String {
        return "$conditionName ➔ d':${String.format("%.2f", dPrimeScore)}|Точность:$accuracyPct%|Ошибок:$totalErrors|Ош.связки:$extraClicks|Ош.формы:$shapeErrors|Лож.тр:$wrongClicks|RT:${avgRtMs}мс"
    }
}

data class VsmbtItem(
    val shapeId: Int,
    val colorId: Int,
    val gridPosition: Int,
    val angleDegree: Float
)

object VsmbtShapeShapes {
    fun drawAttneaveShape(path: Path, shapeId: Int, centerX: Float, centerY: Float, radius: Float) {
        when (shapeId % 8) {
            0 -> { // Аттнев №0: Узкий верхний пик и глубокий левый вырез
                path.moveTo(centerX + radius * 0.20f, centerY - radius * 1.00f)
                path.lineTo(centerX + radius * 0.45f, centerY - radius * 0.30f)
                path.lineTo(centerX + radius * 1.05f, centerY - radius * 0.10f)
                path.lineTo(centerX + radius * 0.30f, centerY + radius * 0.40f)
                path.lineTo(centerX + radius * 0.10f, centerY + radius * 1.00f)
                path.lineTo(centerX - radius * 0.40f, centerY + radius * 0.25f)
                path.lineTo(centerX - radius * 1.00f, centerY - radius * 0.40f)
                path.lineTo(centerX - radius * 0.25f, centerY - radius * 0.50f)
            }
            1 -> { // Аттнев №1: Широкая чаша с глубоким верхним вырезом
                path.moveTo(centerX - radius * 0.95f, centerY - radius * 0.85f)
                path.lineTo(centerX - radius * 0.20f, centerY - radius * 0.15f)
                path.lineTo(centerX + radius * 0.15f, centerY - radius * 0.35f)
                path.lineTo(centerX + radius * 0.95f, centerY - radius * 0.90f)
                path.lineTo(centerX + radius * 0.85f, centerY + radius * 0.35f)
                path.lineTo(centerX + radius * 0.25f, centerY + radius * 0.95f)
                path.lineTo(centerX - radius * 0.45f, centerY + radius * 0.80f)
                path.lineTo(centerX - radius * 1.00f, centerY + radius * 0.15f)
            }
            2 -> { // Аттнев №2: Двойной левый выступ и плоский правый скос
                path.moveTo(centerX - radius * 1.05f, centerY - radius * 0.75f)
                path.lineTo(centerX - radius * 0.25f, centerY - radius * 0.35f)
                path.lineTo(centerX - radius * 0.95f, centerY + radius * 0.10f)
                path.lineTo(centerX - radius * 0.30f, centerY + radius * 0.45f)
                path.lineTo(centerX - radius * 0.85f, centerY + radius * 0.95f)
                path.lineTo(centerX + radius * 0.35f, centerY + radius * 0.75f)
                path.lineTo(centerX + radius * 0.95f, centerY + radius * 0.10f)
                path.lineTo(centerX + radius * 0.40f, centerY - radius * 0.85f)
            }
            3 -> { // Аттнев №3: Крюк с нижним правым выступом
                path.moveTo(centerX + radius * 0.65f, centerY - radius * 0.85f)
                path.lineTo(centerX + radius * 0.95f, centerY + radius * 0.10f)
                path.lineTo(centerX + radius * 0.25f, centerY + radius * 0.25f)
                path.lineTo(centerX + radius * 0.75f, centerY + radius * 1.00f)
                path.lineTo(centerX - radius * 0.40f, centerY + radius * 0.75f)
                path.lineTo(centerX - radius * 0.25f, centerY - radius * 0.05f)
                path.lineTo(centerX - radius * 1.00f, centerY - radius * 0.40f)
                path.lineTo(centerX - radius * 0.15f, centerY - radius * 0.70f)
            }
            4 -> { // Аттнев №4: Асимметричные песочные часы с боковой перетяжкой
                path.moveTo(centerX - radius * 0.85f, centerY - radius * 0.95f)
                path.lineTo(centerX + radius * 0.10f, centerY - radius * 0.70f)
                path.lineTo(centerX + radius * 0.90f, centerY - radius * 0.90f)
                path.lineTo(centerX + radius * 0.35f, centerY - radius * 0.05f)
                path.lineTo(centerX + radius * 0.95f, centerY + radius * 0.85f)
                path.lineTo(centerX - radius * 0.15f, centerY + radius * 0.95f)
                path.lineTo(centerX - radius * 0.80f, centerY + radius * 0.70f)
                path.lineTo(centerX - radius * 0.30f, centerY + radius * 0.05f)
            }
            5 -> { // Аттнев №5: Горизонтальный клин с глубоким нижним вырезом
                path.moveTo(centerX - radius * 0.95f, centerY - radius * 0.35f)
                path.lineTo(centerX - radius * 0.10f, centerY - radius * 0.95f)
                path.lineTo(centerX + radius * 1.00f, centerY - radius * 0.45f)
                path.lineTo(centerX + radius * 0.65f, centerY + radius * 0.25f)
                path.lineTo(centerX + radius * 0.90f, centerY + radius * 0.85f)
                path.lineTo(centerX + radius * 0.10f, centerY + radius * 0.20f)
                path.lineTo(centerX - radius * 0.35f, centerY + radius * 0.90f)
                path.lineTo(centerX - radius * 0.85f, centerY + radius * 0.30f)
            }
            6 -> { // Аттнев №6: Скошенная вилка с узким нижним основанием
                path.moveTo(centerX - radius * 0.90f, centerY - radius * 0.75f)
                path.lineTo(centerX - radius * 0.35f, centerY - radius * 0.25f)
                path.lineTo(centerX - radius * 0.10f, centerY - radius * 1.00f)
                path.lineTo(centerX + radius * 0.35f, centerY - radius * 0.25f)
                path.lineTo(centerX + radius * 0.95f, centerY - radius * 0.80f)
                path.lineTo(centerX + radius * 0.60f, centerY + radius * 0.30f)
                path.lineTo(centerX + radius * 0.05f, centerY + radius * 1.00f)
                path.lineTo(centerX - radius * 0.55f, centerY + radius * 0.35f)
            }
            else -> { // Аттнев №7: Диагональная ступенька с правым уступом
                path.moveTo(centerX - radius * 0.75f, centerY - radius * 0.95f)
                path.lineTo(centerX + radius * 0.05f, centerY - radius * 0.80f)
                path.lineTo(centerX - radius * 0.15f, centerY - radius * 0.20f)
                path.lineTo(centerX + radius * 0.65f, centerY - radius * 0.15f)
                path.lineTo(centerX + radius * 0.95f, centerY + radius * 0.65f)
                path.lineTo(centerX + radius * 0.15f, centerY + radius * 0.95f)
                path.lineTo(centerX - radius * 0.45f, centerY + radius * 0.50f)
                path.lineTo(centerX - radius * 0.90f, centerY - radius * 0.10f)
            }
        }
        path.close()
    }
}
