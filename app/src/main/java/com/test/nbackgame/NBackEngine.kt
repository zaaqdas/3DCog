package com.test.nbackgame

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlin.math.sqrt
import kotlin.random.Random

// ============================================================================
// ИЗОЛИРОВАННЫЙ БЛОК ТРЕНИРОВОК (0-ШАГ И 1-ШАГ)
// Чтобы отключить тренировки в будущем, поменяйте ENABLE_TUTORIALS на false.
// ============================================================================
object NBackTutorialHelper {
    const val ENABLE_TUTORIALS = true
    const val TUTORIAL_0STEP_PARAM = -1
    const val TUTORIAL_1STEP_PARAM = -2
    const val TUTORIAL_1STEP_WAIT_MS = 10000L

    // 6 показов для тренировки 0-ШАГ: 1 опорный + 5 оценочных, среди которых ровно 2 совпадения ("ДА")
    fun generateRandom6Sequence0Step(rand: Random): List<Int> {
        val seq = mutableListOf<Int>()
        seq.add((0..8).random(rand)) // 0-й ход — опорный

        // Из 5 оценочных ходов (индексы 1..5) выбираем ровно 2 позиции для повтора ("ДА")
        val matchFlags = listOf(true, true, false, false, false).shuffled(rand)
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

    // 10 клеток для 1-ШАГ (через 1 клетку): 2 опорных + 8 оценочных (4 "Да" и 4 "Нет")
    fun generateFixed10Sequence1Step(rand: Random): List<Int> {
        val seq = mutableListOf<Int>()
        seq.add((0..8).random(rand))
        seq.add((0..8).filter { it != seq[0] }.random(rand))

        val pattern = listOf(false, true, false, true, false, true, false, true)
        for (isTarget in pattern) {
            val matchCell = seq[seq.size - 2]
            if (isTarget) {
                seq.add(matchCell)
            } else {
                val other = (0..8).filter { it != matchCell && it != seq.last() }.random(rand)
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
    var activeCell by mutableStateOf<Int?>(null)
    var currentTrial by mutableIntStateOf(0)
    var feedbackMessage by mutableStateOf("Приготовьтесь к тесту")
    var hasAnsweredInCurrentTrial = false

    // 2. Счетчики клинических событий
    var hitsCount by mutableIntStateOf(0)
    var falseAlarmsCount by mutableIntStateOf(0)
    var missesCount by mutableIntStateOf(0)
    var correctRejsCount by mutableIntStateOf(0)

    // 3. Внутренние рабочие данные
    private val correctReactionTimes = mutableStateListOf<Long>()
    private val blockHistory = mutableStateListOf<Int>()
    private val rand = Random(System.currentTimeMillis())

    private var trialStartTime = 0L
    private var currentCorrectAnswer = false
    private var currentTrialPosition = -1
    private var tripleSeriesCount = 0
    private var fixedSequence: List<Int> = emptyList()

    val isTutorial0Step: Boolean
        get() = nParam == NBackTutorialHelper.TUTORIAL_0STEP_PARAM

    val isTutorial1Step: Boolean
        get() = nParam == NBackTutorialHelper.TUTORIAL_1STEP_PARAM

    val isAnyTutorial: Boolean
        get() = isTutorial0Step || isTutorial1Step

    val effectiveN: Int
        get() = when {
            isTutorial0Step -> 1
            isTutorial1Step -> 2
            else -> nParam
        }

    val totalTrials: Int
        get() = when {
            nParam == 0 -> 6
            isTutorial0Step -> 6
            isTutorial1Step -> 10
            else -> (20 + nParam)
        }

    val areButtonsVisible: Boolean
        get() = isPlaying && (nParam == 0 || currentTrial >= effectiveN)

    fun startRound() {
        isPlaying = true
        showInstructions = false
    }

    fun prepareBlock() {
        blockHistory.clear()
        currentTrial = 0
        hitsCount = 0
        falseAlarmsCount = 0
        missesCount = 0
        correctRejsCount = 0
        correctReactionTimes.clear()
        tripleSeriesCount = 0
        feedbackMessage = if (isAnyTutorial || nParam == 0) "Приготовьтесь..." else ""

        fixedSequence = when {
            nParam == 0 -> {
                val targets = listOf(4, 4)
                val nonTargets = List(4) { (0..8).filter { it != 4 }.random(rand) }
                (targets + nonTargets).shuffled(rand)
            }
            isTutorial0Step -> NBackTutorialHelper.generateRandom6Sequence0Step(rand)
            isTutorial1Step -> NBackTutorialHelper.generateFixed10Sequence1Step(rand)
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
            isAnyTutorial -> {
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

        hasAnsweredInCurrentTrial = false
        currentCorrectAnswer = isMatch
        currentTrialPosition = nextPos
        activeCell = nextPos
        trialStartTime = System.currentTimeMillis()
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
                if (isAnyTutorial) feedbackMessage = "❌ ОШИБКА! Нужно было нажать ДА"
            } else {
                correctRejsCount++
                if (isAnyTutorial) feedbackMessage = "✅ ПРАВИЛЬНО!"
            }
        }
        blockHistory.add(currentTrialPosition)
        currentTrial++
    }

    fun handleUserAnswer(userPressedYes: Boolean) {
        if (!isPlaying || hasAnsweredInCurrentTrial) return
        if (nParam != 0 && currentTrial < effectiveN) return

        hasAnsweredInCurrentTrial = true
        val rt = System.currentTimeMillis() - trialStartTime

        if (userPressedYes == currentCorrectAnswer) {
            if (userPressedYes) {
                hitsCount++
                correctReactionTimes.add(rt)
            } else {
                correctRejsCount++
            }
            if (nParam == 0) feedbackMessage = "✅ Верно!"
            else if (isAnyTutorial) feedbackMessage = "✅ ПРАВИЛЬНО!"
        } else {
            if (userPressedYes) falseAlarmsCount++ else missesCount++
            if (nParam == 0) feedbackMessage = "❌ Ошибка!"
            else if (isAnyTutorial) feedbackMessage = "❌ ОШИБКА!"
        }
    }

    fun finishBlock(): NBackTestResult? {
        isPlaying = false
        activeCell = null

        if (nParam == 0) {
            val correctDemo = hitsCount + correctRejsCount
            if (correctDemo >= 5) {
                if (NBackTutorialHelper.ENABLE_TUTORIALS) {
                    nParam = NBackTutorialHelper.TUTORIAL_0STEP_PARAM
                    feedbackMessage = "Разминка центра пройдена ($correctDemo из 6). Переход к обучению 0-ШАГ."
                } else {
                    nParam = 1
                    feedbackMessage = "Разминка пройдена ($correctDemo из 6). Переход на 0-ШАГ!"
                }
                showInstructions = true
            } else {
                isAborted = true
                feedbackMessage = "Верно $correctDemo из 6 (допускается не более 1 ошибки)."
            }
            return null
        }

        if (isTutorial0Step) {
            val correctTut = hitsCount + correctRejsCount
            nParam = 1
            feedbackMessage = "Пробный вариант завершен ($correctTut из 5). Теперь основной тест 0-ШАГ!"
            showInstructions = true
            return null
        }

        if (isTutorial1Step) {
            val correctTut = hitsCount + correctRejsCount
            nParam = 2
            feedbackMessage = "Тренировка 1-ШАГ завершена ($correctTut из 8). Теперь основной тест 1-ШАГ!"
            showInstructions = true
            return null
        }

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

        return if (dPrime >= 2.0f && nParam < 4) {
            if (nParam == 1 && NBackTutorialHelper.ENABLE_TUTORIALS) {
                nParam = NBackTutorialHelper.TUTORIAL_1STEP_PARAM
                feedbackMessage = "Уровень 0-ШАГ пройден (d': ${String.format("%.2f", dPrime)})! Переход к тренировке 1-ШАГ."
            } else {
                nParam += 1
                val nextDisplayStep = nParam - 1
                feedbackMessage = "Уровень пройден (d': ${String.format("%.2f", dPrime)})! Переход на ${nextDisplayStep}-ШАГ."
            }
            showInstructions = true
            null
        } else {
            showInstructions = true
            reportResult
        }
    }
}
