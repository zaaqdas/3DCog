package com.test.nbackgame

import android.os.SystemClock
import kotlin.math.max

data class CorsiTestResult(
    val isDirectMode: Boolean,
    val maxSpan: Int,
    val totalCorrect: Int,
    val kesselsScore: Int,
    val avgRtMs: Long,
    override val wrongClicks: Int,
    override val misses: Int,
    override val extraClicks: Int,
    val orderErrors: Int
) : BaseTestResult {
    override val testTag: String get() = if (isDirectMode) "[CR+]" else "[CR-]"
    override val levelName: String get() = if (isDirectMode) "Прямой Корси (Span: $maxSpan)" else "Обратный Корси (Span: $maxSpan)"
    override val mainMetric: String get() = "Балл Кессельса: $kesselsScore"
    override fun toReportString(): String {
        val mode = if (isDirectMode) "Прямой" else "Обратный"
        return "$mode ➔ Длина:$maxSpan | Кэсселс:$kesselsScore [ОК:$totalCorrect | ПР:$misses | ПВ:$extraClicks | ПРД:$orderErrors | RT:${avgRtMs}мс]"
    }
}

class CorsiEngine(private val username: String) {
    var isBackwardMode = false
    var isPlaying = false
    var currentLength = 2
    var attemptNumber = 1
    var levelPassed = false
    var statusText = "Выберите режим и нажмите СТАРТ"

    val targetSequence = mutableListOf<Int>()
    val userSequence = mutableListOf<Int>()

    var maxBlockSpan = 0
    var totalCorrectTrials = 0
    private var startTrialTimeMs = 0L
    private val correctReactionTimes = mutableListOf<Long>()

    var wrongTrialsCount = 0
    var perseverationsCount = 0
    var omissionsCount = 0
    var orderErrorsCount = 0

    fun startTest(backward: Boolean) {
        isBackwardMode = backward
        isPlaying = true
        currentLength = 2
        attemptNumber = 1
        levelPassed = false
        maxBlockSpan = 0
        totalCorrectTrials = 0
        statusText = "Внимание на экран!"
        correctReactionTimes.clear()

        wrongTrialsCount = 0
        perseverationsCount = 0
        omissionsCount = 0
        orderErrorsCount = 0
    }

    fun generateNewSequence() {
        targetSequence.clear()
        userSequence.clear()
        val pool = (0..8).shuffled().toMutableList()
        while (targetSequence.size < currentLength) {
            targetSequence.add(pool.removeAt(0))
        }
    }

    fun startInputStage() {
        statusText = "Повторите последовательность!"
        startTrialTimeMs = SystemClock.elapsedRealtime()
    }

    fun handleBlockClick(blockId: Int): CorsiTestResult? {
        if (!isPlaying) return null

        // Классическая внутрипробная персеверация: повторное нажатие любого уже нажатого в текущей цепочке кубика
        if (blockId in userSequence) {
            perseverationsCount++
        }

        userSequence.add(blockId)

        if (userSequence.size == targetSequence.size) {
            return finalizeCurrentTrial(isTimeout = false)
        }
        return null
    }

    fun handleInputTimeout(): CorsiTestResult? {
        if (!isPlaying) return null
        val missedCount = (targetSequence.size - userSequence.size).coerceAtLeast(1)
        omissionsCount += missedCount
        return finalizeCurrentTrial(isTimeout = true)
    }

    private fun finalizeCurrentTrial(isTimeout: Boolean): CorsiTestResult? {
        val isTrialCorrect = if (isTimeout) false else evaluateCurrentTrial()

        if (isTrialCorrect) {
            totalCorrectTrials++
            maxBlockSpan = max(maxBlockSpan, currentLength)
            levelPassed = true
            statusText = "✅ Верно!"
        } else {
            wrongTrialsCount++
            statusText = if (isTimeout) "⏰ Время вышло (5 сек)!" else "❌ Ошибка!"
        }

        // Классический протокол Кессельса: на каждой длине предъявляются 2 попытки.
        // Если хотя бы 1 из 2 попыток верна — переход на следующую длину; если обе провалены — стоп.
        if (attemptNumber == 1) {
            attemptNumber = 2
        } else {
            if (levelPassed) {
                currentLength++
                attemptNumber = 1
                levelPassed = false
            } else {
                isPlaying = false
            }
        }

        if (currentLength > 9) {
            isPlaying = false
        }

        if (!isPlaying) {
            return generateFinalResultReport()
        }
        userSequence.clear()
        return null
    }

    private fun generateFinalResultReport(): CorsiTestResult {
        val kessels = maxBlockSpan * totalCorrectTrials
        val avgRT = if (correctReactionTimes.isNotEmpty()) correctReactionTimes.average().toLong() else 0L
        statusText = "Тест окончен!"

        return CorsiTestResult(
            isDirectMode = !isBackwardMode,
            maxSpan = maxBlockSpan,
            totalCorrect = totalCorrectTrials,
            kesselsScore = kessels,
            avgRtMs = avgRT,
            wrongClicks = wrongTrialsCount,
            misses = omissionsCount,
            extraClicks = perseverationsCount,
            orderErrors = orderErrorsCount
        )
    }

    private fun evaluateCurrentTrial(): Boolean {
        val rt = (SystemClock.elapsedRealtime() - startTrialTimeMs).coerceAtLeast(0L)
        val expected = if (isBackwardMode) targetSequence.reversed() else targetSequence

        var isPerfectMatch = true
        if (userSequence.size != expected.size) {
            isPerfectMatch = false
        } else {
            for (i in userSequence.indices) {
                if (userSequence[i] != expected[i]) {
                    isPerfectMatch = false
                    break
                }
            }
        }

        if (isPerfectMatch) {
            correctReactionTimes.add(rt)
            return true
        }

        if (userSequence.size == expected.size) {
            val userSorted = userSequence.sorted()
            val expectedSorted = expected.sorted()
            if (userSorted == expectedSorted) {
                orderErrorsCount++
            }
        }
        return false
    }
}
