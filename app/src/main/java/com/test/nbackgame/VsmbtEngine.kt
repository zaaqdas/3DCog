package com.test.nbackgame

import android.os.SystemClock
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlin.math.log
import kotlin.math.sqrt

object VsmbtStatisticsHelper {
    fun pToZ(p: Double): Double {
        if (p <= 0.0 || p >= 1.0) return 0.0
        val t = sqrt(-2.0 * log(if (p < 0.5) p else 1.0 - p, Math.E))
        val c0 = 2.515517
        val c1 = 0.802853
        val c2 = 0.010328
        val d1 = 1.432788
        val d2 = 0.189269
        val d3 = 0.001308
        val z = t - ((c0 + c1 * t + c2 * t * t) / (1.0 + d1 * t + d2 * t * t + d3 * t * t * t))
        return if (p < 0.5) -z else z
    }

    fun adjustRate(count: Int, total: Int): Double {
        if (total <= 0) return 0.5
        if (count == 0) return 0.5 / total
        if (count == total) return (total - 0.5) / total
        return count.toDouble() / total
    }
}

private enum class ClinicalStage {
    CALIBRATE_2,
    CALIBRATE_3,
    MAIN_SHAPE_20,
    TRAIN_BINDING_4,
    MAIN_BINDING_20
}

class VsmbtEngine(private val username: String) {
    var currentFieldType by mutableStateOf(VsmbtFieldType.GRID_3X3)
    var currentCondition by mutableStateOf(VsmbtCondition.SHAPE_ONLY)
    var currentPhase by mutableStateOf(VsmbtPhase.FIXATION)
    var isPlaying by mutableStateOf(false)

    var isDemoMode by mutableStateOf(true)
    var currentRound by mutableIntStateOf(1)
    var maxRounds by mutableIntStateOf(4)
    var sampleSize by mutableIntStateOf(2)

    val currentItems = mutableStateListOf<VsmbtItem>()
    val testItems = mutableStateListOf<VsmbtItem>()

    var isDifferentRound by mutableStateOf(false)
    var statusText by mutableStateOf("Готово к старту")

    var instructionTitle by mutableStateOf("")
    var instructionBody by mutableStateOf("")
    var instructionButtonText by mutableStateOf("ПРОДОЛЖИТЬ")
    var abortReasonText by mutableStateOf("")

    var totalChangedTrials by mutableIntStateOf(0)
    var totalSameTrials by mutableIntStateOf(0)
    var trueHitsCount by mutableIntStateOf(0)
    var falseAlarmsCount by mutableIntStateOf(0)
    var missesCount by mutableIntStateOf(0)
    var correctRejectionsCount by mutableIntStateOf(0)

    var conjunctionErrorsCount by mutableIntStateOf(0)
    var shapeFeatureErrorsCount by mutableIntStateOf(0)
    var colorFeatureErrorsCount by mutableIntStateOf(0)

    private var startRoundTimeMs = 0L
    private var lastAnswerClickMs = 0L
    private val correctReactionTimes = mutableListOf<Long>()
    private val balancedTrialTypes = mutableListOf<Boolean>()

    private var clinicalStage = ClinicalStage.CALIBRATE_2
    private var calibratedLoad = 2
    private var stageCorrectCount = 0

    fun startTest() {
        currentFieldType = VsmbtFieldType.GRID_3X3
        isPlaying = true
        lastAnswerClickMs = 0L
        correctReactionTimes.clear()
        resetScoreCounters()
        setupClinicalStage(ClinicalStage.CALIBRATE_2)
    }

    fun confirmInstructionAndContinue() {
        if (currentPhase == VsmbtPhase.INSTRUCTION) {
            currentPhase = VsmbtPhase.FIXATION
        }
    }

    private fun showInstructionScreen(title: String, body: String, btnText: String = "ПРОДОЛЖИТЬ") {
        instructionTitle = title
        instructionBody = body
        instructionButtonText = btnText
        currentPhase = VsmbtPhase.INSTRUCTION
    }

    private fun setupClinicalStage(stage: ClinicalStage) {
        clinicalStage = stage
        stageCorrectCount = 0
        currentRound = 1

        when (stage) {
            ClinicalStage.CALIBRATE_2 -> {
                isDemoMode = true
                sampleSize = 2
                currentCondition = VsmbtCondition.SHAPE_ONLY
                maxRounds = 4
                buildBalancedTrials(4)
                showInstructionScreen(
                    title = TestInstructions.PARRA_STAGE_CALIB2_TITLE,
                    body = TestInstructions.PARRA_STAGE_CALIB2_BODY,
                    btnText = "СТАРТ"
                )
            }
            ClinicalStage.CALIBRATE_3 -> {
                isDemoMode = true
                sampleSize = 3
                currentCondition = VsmbtCondition.SHAPE_ONLY
                maxRounds = 6
                buildBalancedTrials(6)
                showInstructionScreen(
                    title = TestInstructions.PARRA_STAGE_CALIB3_TITLE,
                    body = TestInstructions.PARRA_STAGE_CALIB3_BODY,
                    btnText = "ПРОДОЛЖИТЬ"
                )
            }
            ClinicalStage.MAIN_SHAPE_20 -> {
                isDemoMode = false
                sampleSize = calibratedLoad
                currentCondition = VsmbtCondition.SHAPE_ONLY
                maxRounds = 20
                buildBalancedTrials(20)
                showInstructionScreen(
                    title = TestInstructions.parraStageShapeTitle(calibratedLoad),
                    body = TestInstructions.parraStageShapeBody(calibratedLoad),
                    btnText = "СТАРТ"
                )
            }
            ClinicalStage.TRAIN_BINDING_4 -> {
                isDemoMode = true
                sampleSize = calibratedLoad
                currentCondition = VsmbtCondition.BINDING
                maxRounds = 4
                buildBalancedTrials(4)
                showInstructionScreen(
                    title = TestInstructions.parraStageBindingTitle(calibratedLoad),
                    body = TestInstructions.PARRA_STAGE_BINDING_BODY,
                    btnText = "СТАРТ"
                )
            }
            ClinicalStage.MAIN_BINDING_20 -> {
                isDemoMode = false
                sampleSize = calibratedLoad
                currentCondition = VsmbtCondition.BINDING
                maxRounds = 20
                buildBalancedTrials(20)
                currentPhase = VsmbtPhase.FIXATION
            }
        }
    }

    private fun buildBalancedTrials(count: Int) {
        balancedTrialTypes.clear()
        val half = count / 2
        repeat(half) { balancedTrialTypes.add(true) }
        repeat(count - half) { balancedTrialTypes.add(false) }
        balancedTrialTypes.shuffle()
    }

    private fun resetScoreCounters() {
        totalChangedTrials = 0
        totalSameTrials = 0
        trueHitsCount = 0
        falseAlarmsCount = 0
        missesCount = 0
        correctRejectionsCount = 0
        conjunctionErrorsCount = 0
        shapeFeatureErrorsCount = 0
        colorFeatureErrorsCount = 0
    }
    fun generateRoundData() {
        currentItems.clear()
        testItems.clear()

        statusText = when (clinicalStage) {
            ClinicalStage.CALIBRATE_2 -> "Калибровка (2 фиг.): $currentRound/$maxRounds"
            ClinicalStage.CALIBRATE_3 -> "Калибровка (3 фиг.): $currentRound/$maxRounds"
            ClinicalStage.MAIN_SHAPE_20 -> "Блок 1 (Форма, $calibratedLoad фиг.): $currentRound/$maxRounds"
            ClinicalStage.TRAIN_BINDING_4 -> "Обучение (Связка, $calibratedLoad фиг.): $currentRound/$maxRounds"
            ClinicalStage.MAIN_BINDING_20 -> "Блок 2 (Связка, $calibratedLoad фиг.): $currentRound/$maxRounds"
        }

        val trialIdx = (currentRound - 1).coerceIn(0, balancedTrialTypes.lastIndex)
        isDifferentRound = balancedTrialTypes[trialIdx]

        if (!isDemoMode) {
            if (isDifferentRound) totalChangedTrials++ else totalSameTrials++
        }

        val shapePool = (0..7).shuffled().take(sampleSize)
        val colorPool = if (currentCondition == VsmbtCondition.SHAPE_ONLY) {
            List(sampleSize) { 0 }
        } else {
            (0..7).shuffled().take(sampleSize)
        }

        val studyGridPositions = (0..8).shuffled().take(sampleSize)
        val testGridPositions = (0..8).shuffled().take(sampleSize)

        for (i in 0 until sampleSize) {
            currentItems.add(
                VsmbtItem(
                    shapeId = shapePool[i],
                    colorId = colorPool[i],
                    gridPosition = studyGridPositions[i],
                    angleDegree = 0f
                )
            )
        }

        if (!isDifferentRound) {
            for (i in 0 until sampleSize) {
                testItems.add(
                    VsmbtItem(
                        shapeId = currentItems[i].shapeId,
                        colorId = currentItems[i].colorId,
                        gridPosition = testGridPositions[i],
                        angleDegree = 0f
                    )
                )
            }
        } else {
            when (currentCondition) {
                VsmbtCondition.SHAPE_ONLY -> {
                    val newShape = (0..7).filter { it !in shapePool }.random()
                    val changeIdx = (0 until sampleSize).random()
                    for (i in 0 until sampleSize) {
                        val shape = if (i == changeIdx) newShape else currentItems[i].shapeId
                        testItems.add(
                            VsmbtItem(
                                shapeId = shape,
                                colorId = currentItems[i].colorId,
                                gridPosition = testGridPositions[i],
                                angleDegree = 0f
                            )
                        )
                    }
                }
                VsmbtCondition.BINDING -> {
                    val swapIndices = (0 until sampleSize).shuffled().take(2)
                    val idx0 = swapIndices.first()
                    val idx1 = swapIndices.last()
                    for (i in 0 until sampleSize) {
                        val color = when (i) {
                            idx0 -> currentItems[idx1].colorId
                            idx1 -> currentItems[idx0].colorId
                            else -> currentItems[i].colorId
                        }
                        testItems.add(
                            VsmbtItem(
                                shapeId = currentItems[i].shapeId,
                                colorId = color,
                                gridPosition = testGridPositions[i],
                                angleDegree = 0f
                            )
                        )
                    }
                }
                else -> {}
            }
        }
    }

    fun startInputStage() {
        currentPhase = VsmbtPhase.TEST_DISPLAY
        statusText = if (isDemoMode) "ОБУЧЕНИЕ: Состав изменился?" else "Состав ИЗМЕНИЛСЯ?"
        startRoundTimeMs = SystemClock.elapsedRealtime()
    }

    fun handleUserAnswer(userPressedDifferent: Boolean): VsmbtResult? {
        if (currentPhase != VsmbtPhase.TEST_DISPLAY) return null
        val now = SystemClock.elapsedRealtime()
        if (now - lastAnswerClickMs < 220L) return null
        lastAnswerClickMs = now

        val rt = (now - startRoundTimeMs).coerceAtLeast(0L)

        val isCorrect = (userPressedDifferent == isDifferentRound)
        if (isCorrect) {
            stageCorrectCount++
            if (!isDemoMode) {
                correctReactionTimes.add(rt)
                if (isDifferentRound) trueHitsCount++ else correctRejectionsCount++
            }
            statusText = "✅ ВЕРНО!"
        } else {
            if (!isDemoMode) {
                if (isDifferentRound) {
                    missesCount++
                    when (currentCondition) {
                        VsmbtCondition.SHAPE_ONLY -> shapeFeatureErrorsCount++
                        VsmbtCondition.BINDING -> conjunctionErrorsCount++
                        else -> {}
                    }
                } else {
                    falseAlarmsCount++
                }
            }
            statusText = "❌ ОШИБКА!"
        }

        currentPhase = VsmbtPhase.FEEDBACK
        currentRound++

        if (currentRound > maxRounds) {
            return handleClinicalStageTransition()
        }
        return null
    }

    private fun handleClinicalStageTransition(): VsmbtResult? {
        when (clinicalStage) {
            ClinicalStage.CALIBRATE_2 -> {
                if (stageCorrectCount >= 3) {
                    calibratedLoad = 2
                    setupClinicalStage(ClinicalStage.CALIBRATE_3)
                } else {
                    isPlaying = false
                    abortReasonText = "Порог на 2 фигурах не пройден ($stageCorrectCount из 4)."
                    currentPhase = VsmbtPhase.ABORTED
                }
                return null
            }
            ClinicalStage.CALIBRATE_3 -> {
                calibratedLoad = if (stageCorrectCount >= 5) 3 else 2
                setupClinicalStage(ClinicalStage.MAIN_SHAPE_20)
                return null
            }
            ClinicalStage.MAIN_SHAPE_20 -> {
                setupClinicalStage(ClinicalStage.TRAIN_BINDING_4)
                return null
            }
            ClinicalStage.TRAIN_BINDING_4 -> {
                setupClinicalStage(ClinicalStage.MAIN_BINDING_20)
                return null
            }
            ClinicalStage.MAIN_BINDING_20 -> {
                return finishTestAndBuildResult()
            }
        }
    }

    private fun finishTestAndBuildResult(): VsmbtResult {
        isPlaying = false
        val totalTrials = (totalChangedTrials + totalSameTrials).coerceAtLeast(1)
        val adjustedHR = VsmbtStatisticsHelper.adjustRate(trueHitsCount, totalChangedTrials)
        val adjustedFA = VsmbtStatisticsHelper.adjustRate(falseAlarmsCount, totalSameTrials)

        val zHit = VsmbtStatisticsHelper.pToZ(adjustedHR)
        val zFA = VsmbtStatisticsHelper.pToZ(adjustedFA)
        val dPrime = (zHit - zFA).toFloat()

        val rawHitRatePct = if (totalChangedTrials > 0) ((trueHitsCount.toFloat() / totalChangedTrials) * 100).toInt() else 0
        val rawCrRatePct = if (totalSameTrials > 0) ((correctRejectionsCount.toFloat() / totalSameTrials) * 100).toInt() else 0
        val accuracy = (((trueHitsCount + correctRejectionsCount).toFloat() / totalTrials) * 100).toInt()
        val avgRT = if (correctReactionTimes.isNotEmpty()) correctReactionTimes.average().toLong() else 0L

        return VsmbtResult(
            conditionName = "Клин.прот ($calibratedLoad фиг.)",
            accuracyPct = accuracy,
            hitRatePct = rawHitRatePct,
            crRatePct = rawCrRatePct,
            dPrimeScore = dPrime,
            avgRtMs = avgRT,
            wrongClicks = falseAlarmsCount,
            misses = missesCount,
            extraClicks = conjunctionErrorsCount,
            shapeErrors = shapeFeatureErrorsCount,
            colorErrors = colorFeatureErrorsCount
        )
    }
}
