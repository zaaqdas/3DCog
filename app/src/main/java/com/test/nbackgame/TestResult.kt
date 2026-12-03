package com.test.nbackgame

// Единый интерфейс-контракт для всех нейропсихологических тестов в приложении
interface BaseTestResult {
    val testTag: String
    val levelName: String
    val mainMetric: String
    val wrongClicks: Int
    val misses: Int
    val extraClicks: Int

    fun toReportString(): String
}
