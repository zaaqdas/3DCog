package com.test.nbackgame

import android.os.SystemClock
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlin.math.sqrt
import kotlin.random.Random

// ============================================================================
// ЗАПИСЬ ШАГА ДЛЯ ОТЛАДОЧНОГО ОКНА КОНТРОЛЯ
// ============================================================================
data class DebugTrialLog(
    val trialNumber: Int,      // Порядковый номер показа (1, 2, 3...)
    val squareNumber: Int,     // Номер квадрата 1..9 (123 / 456 / 789)
    val isTarget: Boolean,     // true -> Зеленый (ДА), false -> Красный (не нажимать)
    val isReference: Boolean   // true -> Опорный ход в начале блока (нажимать еще нельзя)
)

// ============================================================================
// ИЗОЛИРОВАННЫЙ БЛОК ТРЕНИРОВКИ 0-ШАГ
// ============================================================================
object NBackTutorialHelper {
    const val TUTORIAL_0STEP_PARAM = -1

    // 7 показов: 1 опорный + 6 оценочных ходов, среди которых ровно 2 совпадения ("ДА")
    fun generateRandom7Sequence0Step(rand: Random): List<Int> {
        val seq = mutableListOf<Int>()
        seq.add((0..8).random(rand)) // 0-й ход — опорный

        val matchFlags = listOf(true, true, false, false, false, false).shuffled(rand)
        for (isMatch in matchFlags) {
            val prevCell = seq.last()
            if (isMatch) {
                seq.add(prevCell)
            } else {
                val other = (0..8).filter { it != prevCell }.random(rand)
                seq.add(other)
            }
        }
        return seq
    }
}

class NBackEngine(private val username: String) {

    // 1. Состояние процесса и интерфейса
    var nParam by mutableIntStateOf(0)
    var isPlaying by mutableStateOf(false)
    var isAborted by mutableStateOf(false)
    var showInstructions by mutableStateOf(true)
    var showTrainingSummary by mutableStateOf(false)
    var activeCell by mutableStateOf<Int?>(null)
    var currentTrial by mutableIntStateOf(0)
    var feedbackMessage by mutableStateOf("Приготовьтесь к тесту")
    var hasAnsweredInCurrentTrial = false

    // Лог ходов текущего раунда для отладочной панели слева
    val debugTrialLogs = mutableStateListOf<DebugTrialLog>()

    // 2. Счетчики клинических событий
    var hitsCount by mutableIntStateOf(0)
    var falseAlarmsCount by mutableIntStateOf(0)
    var missesCount by mutableIntStateOf(0)
    var correctRejsCount by mutableIntStateOf(0)

    // 3. Внутренние рабочие данные
    private val correctReactionTimes = mutableStateListOf<Long>()
    private val blockHistory = mutableStateListOf<Int>()
    private val rand = Random(SystemClock.elapsedRealtime())

    private var trialStartTime = 0L
    private var currentCorrectAnswer = false
    private var currentTrialPosition = -1
    private var tripleSeriesCount = 0
    private var fixedSequence: List<Int> = emptyList()

    val isTutorial0Step: Boolean
        get() = nParam == NBackTutorialHelper.TUTORIAL_0STEP_PARAM

    val effectiveN: Int
        get() = if (isTutorial0Step) 1 else nParam

    val totalTrials: Int
        get() = when {
            nParam == 0 -> 6
            isTutorial0Step -> 7 // 1 опорный + 6 оценочных ходов
            else -> (20 + nParam)
        }

    val areButtonsVisible: Boolean
        get() = isPlaying && (nParam == 0 || currentTrial >= effectiveN)

    val avgTrainingRtMs: Long
        get() = if (correctReactionTimes.isNotEmpty()) correctReactionTimes.average().toLong() else 0L

    fun selectLevelForDebug(targetNParam: Int) {
        nParam = targetNParam
        isPlaying = false
        isAborted = false
        showTrainingSummary = false
        showInstructions = true
        debugTrialLogs.clear()
        feedbackMessage = when (targetNParam) {
            0 -> "Выбран уровень: РАЗМИНКА (ЦЕНТР)"
            else -> "Выбран уровень: ${targetNParam - 1}-ШАГ"
        }
    }

    fun startRound() {
        isPlaying = true
        showInstructions = false
        showTrainingSummary = false
    }

    fun start0StepTraining() {
        nParam = NBackTutorialHelper.TUTORIAL_0STEP_PARAM
        startRound()
    }

    fun start0StepMainTest() {
        nParam = 1
        startRound()
    }

    fun returnFromTrainingToInstruction() {
        nParam = 1
        showTrainingSummary = false
        showInstructions = true
        feedbackMessage = "Тренировка завершена. Вы можете повторить тренинг или начать зачетный тест."
    }

    fun advanceToNextLevel(nextNParam: Int) {
        nParam = nextNParam
        isPlaying = false
        isAborted = false
        showTrainingSummary = false
        showInstructions = true
        val displayStep = nextNParam - 1
        feedbackMessage = "Уровень пройден! Переход на ${displayStep}-ШАГ."
    }

    fun prepareBlock() {
        blockHistory.clear()
        debugTrialLogs.clear()
        currentTrial = 0
        hitsCount = 0
        falseAlarmsCount = 0
        missesCount = 0
        correctRejsCount = 0
        correctReactionTimes.clear()
        tripleSeriesCount = 0
        feedbackMessage = if (isTutorial0Step || nParam == 0) "Приготовьтесь..." else ""
        fixedSequence = when {
            nParam == 0 -> {
                val targets = listOf(4, 4)
                val nonTargets = List(4) { (0..8).filter { it != 4 }.random(rand) }
                (targets + nonTargets).shuffled(rand)
            }
            isTutorial0Step -> NBackTutorialHelper.generateRandom7Sequence0Step(rand)
            else -> emptyList()
        }
    }

    fun generateNextTrial(): Int {
        var nextPos = -1
        var isMatch = false

        when {
            nParam == 0 -> {
                nextPos = fixedSequence[currentTrial]
                isMatch = (nextPos == 4)
            }
            isTutorial0Step -> {
                nextPos = fixedSequence[currentTrial]
                isMatch = (currentTrial >= effectiveN) && (nextPos == blockHistory[blockHistory.size - effectiveN])
            }
            else -> {
                var currentMatchChainLength = 0
                if (blockHistory.size >= nParam) {
                    var idx = blockHistory.size - 1
                    while (idx >= nParam) {
                        if (blockHistory[idx] == blockHistory[idx - nParam]) {
                            currentMatchChainLength++
                            idx--
                        } else {
                            break
                        }
                    }
                }

                val canExtendChain = when {
                    currentMatchChainLength >= 3 -> false
                    currentMatchChainLength == 2 -> tripleSeriesCount < 2
                    else -> true
                }

                val allowMatch = (blockHistory.size >= nParam) && canExtendChain
                val wantTarget = allowMatch && (rand.nextInt(1, 101) <= 33)

                if (wantTarget) {
                    nextPos = blockHistory[blockHistory.size - nParam]
                    isMatch = true
                    if (currentMatchChainLength == 2) {
                        tripleSeriesCount++
                    }
                } else {
                    val forbidden = mutableSetOf<Int>()
                    if (blockHistory.size >= nParam) {
                        forbidden.add(blockHistory[blockHistory.size - nParam])
                    }
                    if (blockHistory.isNotEmpty() && nParam >= 2) {
                        forbidden.add(blockHistory.last())
                    }
                    val allowedCells = (0..8).filter { it !in forbidden }
                    nextPos = if (allowedCells.isNotEmpty()) allowedCells.random(rand) else (0..8).random(rand)
                    isMatch = (blockHistory.size >= nParam) && (nextPos == blockHistory[blockHistory.size - nParam])
                }
            }
        }

        val isReferenceTrial = (nParam != 0) && (currentTrial < effectiveN)
        debugTrialLogs.add(
            DebugTrialLog(
                trialNumber = currentTrial + 1,
                squareNumber = nextPos + 1,
                isTarget = isMatch,
                isReference = isReferenceTrial
            )
        )

        hasAnsweredInCurrentTrial = false
        currentCorrectAnswer = isMatch
        currentTrialPosition = nextPos
        activeCell = nextPos
        trialStartTime = SystemClock.elapsedRealtime()
        return nextPos
    }

    fun hideStimulus() {
        activeCell = null
    }

    fun finalizeCurrentTrial() {
        val isScoredTrial = (nParam == 0) || (currentTrial >= effectiveN)
        if (!hasAnsweredInCurrentTrial && isScoredTrial) {
            if (currentCorrectAnswer) {
                missesCount++
                if (isTutorial0Step) feedbackMessage = "❌ ОШИБКА! Нужно было нажать ДА"
            } else {
                correctRejsCount++
                if (isTutorial0Step) feedbackMessage = "✅ ПРАВИЛЬНО!"
            }
        }
        blockHistory.add(currentTrialPosition)
        currentTrial++
    }

    fun handleUserAnswer(userPressedYes: Boolean) {
        if (!isPlaying || hasAnsweredInCurrentTrial) return
        if (nParam != 0 && currentTrial < effectiveN) return

        hasAnsweredInCurrentTrial = true
        val rt = (SystemClock.elapsedRealtime() - trialStartTime).coerceAtLeast(0L)

        if (userPressedYes == currentCorrectAnswer) {
            if (userPressedYes) {
                hitsCount++
                correctReactionTimes.add(rt)
            } else {
                correctRejsCount++
            }
            if (nParam == 0) feedbackMessage = "✅ Верно!"
            else if (isTutorial0Step) feedbackMessage = "✅ ПРАВИЛЬНО!"
        } else {
            if (userPressedYes) falseAlarmsCount++ else missesCount++
            if (nParam == 0) feedbackMessage = "❌ Ошибка!"
            else if (isTutorial0Step) feedbackMessage = "❌ ОШИБКА!"
        }
    }

    fun finishBlock(): NBackTestResult? {
        isPlaying = false
        activeCell = null

        // Этап 1: Центральный квадрат (6 показов, минимум 5 правильных)
        if (nParam == 0) {
            val correctDemo = hitsCount + correctRejsCount
            if (correctDemo >= 5) {
                nParam = 1
                feedbackMessage = "Разминка центра пройдена ($correctDemo из 6). Выберите «Тренинг» или «Тест» 0-ШАГ."
                showInstructions = true
            } else {
                isAborted = true
                feedbackMessage = "Верно $correctDemo из 6 (допускается не более 1 ошибки)."
            }
            return null
        }

        // Этап 2А: Тренинг 0-ШАГ -> показываем карточку результатов тренинга
        if (isTutorial0Step) {
            showTrainingSummary = true
            showInstructions = false
            return null
        }

        // Этап 2Б / Этап 3+: Зачетный раунд -> считаем метрики и всегда возвращаем отчет
        val totalT = hitsCount + missesCount
        val totalNT = falseAlarmsCount + correctRejsCount

        val rawHrPct = if (totalT > 0) ((hitsCount.toFloat() / totalT) * 100).toInt() else 0
        val rawFarPct = if (totalNT > 0) ((falseAlarmsCount.toFloat() / totalNT) * 100).toInt() else 0

        val adjustedHR = VsmbtStatisticsHelper.adjustRate(hitsCount, totalT)
        val adjustedFA = VsmbtStatisticsHelper.adjustRate(falseAlarmsCount, totalNT)
        val dPrime = (VsmbtStatisticsHelper.pToZ(adjustedHR) - VsmbtStatisticsHelper.pToZ(adjustedFA)).toFloat()

        val avgRT = if (correctReactionTimes.isNotEmpty()) correctReactionTimes.average().toLong() else 0L
        val scoredTrialsCount = (totalT + totalNT).coerceAtLeast(1)
        val accuracy = (((hitsCount + correctRejsCount).toFloat() / scoredTrialsCount) * 100).toInt()

        var cvRt = 0f
        if (correctReactionTimes.size > 1 && avgRT > 0) {
            val variance = correctReactionTimes.map { (it - avgRT) * (it - avgRT) }.sum().toDouble() / correctReactionTimes.size
            val stdDev = sqrt(variance)
            cvRt = (stdDev / avgRT).toFloat()
        }

        val reportResult = NBackTestResult(
            nLevel = nParam,
            dPrime = dPrime,
            accuracyPct = accuracy,
            hrPct = rawHrPct,
            farPct = rawFarPct,
            avgRtMs = avgRT,
            cvRt = cvRt,
            wrongClicks = falseAlarmsCount,
            misses = missesCount
        )
        PocketDatabase.saveStat(username, reportResult)

        showInstructions = true
        return reportResult
    }
}
