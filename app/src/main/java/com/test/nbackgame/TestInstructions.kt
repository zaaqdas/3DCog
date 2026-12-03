package com.test.nbackgame

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.test.nbackgame.ui.theme.*

object TestInstructions {

    // =========================================================================
    // 1. ТЕСТ N-BACK (SpatialNBack.kt)
    // =========================================================================
    val NBACK_CENTER_WARMUP = """
   «Сейчас на экране будет сетка. В ней будет загораться синий квадрат. По одной клетке. Ваша задача — нажимать на кнопку «да» только когда квадрат загорится в той же клетке, что и в предыдущий раз. 
   Это пробный вариант, попробуйте не спеша его пройти. """.trimIndent()

    val NBACK_1BACK_TUTORIAL = """
        Сейчас на экране будет сетка. В ней будет загораться синий квадрат. По одной клетке. Ваша задача — нажимать на кнопку «да» только когда квадрат загорится в той же клетке, что и в предыдущий раз. Я включу пробный вариант, попробуйте не спеша его пройти.
    """.trimIndent()

    val NBACK_1STEP_TUTORIAL_TOP = """
        Теперь правило сложнее. Нажимайте, если квадрат загорится в той же клетке, что и две позиции назад. То есть через одну.
        Прежде чем приступить к выполнению, посмотрите пример:
    """.trimIndent()

    val NBACK_1STEP_TUTORIAL_BOTTOM = """
        В данном примере только на четвертой и пятой сетке мы нажимаем «Да», поскольку синий квадрат повторяется на том же месте, что и две позиции назад (а не одну, как в уже пройденном Вами тесте).
        Если правило понятно — приступаем.
    """.trimIndent()

    val NBACK_1STEP_MAIN = """
        Теперь зачёт. Так же: нажимайте, если квадрат в той же клетке, что и две позиции назад. Через одну. Квадрат будет появляться быстрее. Поехали.
    """.trimIndent()

    fun nbackMainLevel(nParam: Int): String = when (nParam) {
        1 -> """
            Зачёт (20 предъявлений, с лимитом времени)
            «Теперь зачёт. Так же: нажимайте, если квадрат в той же клетке, что и предыдущий. Но теперь квадрат будет появляться быстрее. Не спешите, но и не задерживайтесь. Поехали».
        """.trimIndent()
        2 -> NBACK_1STEP_MAIN
        else -> {
            val skipCount = nParam - 1
            """
            Нажимайте [ДА], только если позиция квадрата совпала с той, что была через $skipCount клетку(и) назад (${skipCount}-ШАГ). Если не совпало — ничего не нажимайте.
            """.trimIndent()
        }
    }

    // Визуальная схема-пример для инструкции 0-ШАГ (повтор подряд)
    @Composable
    fun NBack0StepVisualGuide() {
        val steps = listOf(
            Pair(2, false),
            Pair(7, false),
            Pair(7, true),
            Pair(2, false),
            Pair(3, false),
            Pair(3, true)
        )
        NBackGridSequenceRow(steps)
    }

    // Визуальная схема-пример для инструкции 1-ШАГ (через одну позицию)
    @Composable
    fun NBack1StepVisualGuide() {
        val steps = listOf(
            Pair(2, false),
            Pair(7, false),
            Pair(4, false),
            Pair(7, true),
            Pair(4, true),
            Pair(3, false)
        )
        NBackGridSequenceRow(steps)
    }

    @Composable
    private fun NBackGridSequenceRow(steps: List<Pair<Int, Boolean>>) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.Top
        ) {
            steps.forEach { (activeCell, isMatch) ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .border(
                                width = if (isMatch) 1.5.dp else 1.dp,
                                color = if (isMatch) CogSuccessGreen else CogBorder,
                                shape = RoundedCornerShape(4.dp)
                            )
                            .padding(2.5.dp),
                        verticalArrangement = Arrangement.spacedBy(2.5.dp)
                    ) {
                        for (r in 0..2) {
                            Row(horizontalArrangement = Arrangement.spacedBy(2.5.dp)) {
                                for (c in 0..2) {
                                    val lit = (r * 3 + c) == activeCell
                                    Box(
                                        modifier = Modifier
                                            .size(18.dp)
                                            .background(
                                                color = if (lit) CogPrimaryBlue else CogSurfaceVariant,
                                                shape = RoundedCornerShape(2.dp)
                                            )
                                    )
                                }
                            }
                        }
                    }

                    Text(
                        text = if (isMatch) "ДА" else " ",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = CogSuccessGreen
                    )
                }
            }
        }
    }


    // =========================================================================
    // 2. ТЕСТ КОРСИ (CorsiTest.kt)
    // =========================================================================
    val CORSI_DIRECT = """
        Сейчас на экране будут загораться квадраты. По одному. Ваша задача — запомнить, в каком порядке они загорались, и потом повторить этот порядок. Нажимайте на квадраты в том же порядке.
        Вначале будет два квадрата. Потом — снова два, но другие. Дальше будет три, тоже два раза. Потом четыре. Каждый раз дается по две попытки, как минимум одна из них должна быть успешной, чтобы тест продолжался.
        Не надо спешить. Главное — запомнить порядок, в котором они загорались. Если ошибся — это нормально, будет еще одна попытка с таким же количеством.
    """.trimIndent()

    val CORSI_BACKWARD = """
        Сейчас на экране будут загораться квадраты. По одному. Ваша задача — запомнить, в каком порядке они загорались, и затем нажать их в строго ОБРАТНОМ порядке — от последнего к первому.
        Вначале будет два квадрата. Потом — снова два, но другие. Дальше будет три, тоже два раза. Потом четыре. Каждый раз дается по две попытки, как минимум одна из них должна быть успешной, чтобы тест продолжался.
        Не надо спешить. Главное — удержать порядок, в котором они загорались. Если ошибся — это нормально, будет еще одна попытка с таким же количеством.
    """.trimIndent()


    // =========================================================================
    // 3. ТЕСТ ПАРРА / VSMBT (VsmbtTest.kt)
    // =========================================================================
    val PARRA_MAIN_1 = """
        1. Калибровка: сначала 2 фигуры (4 раунда), при успехе ≥ 3 из 4 — повышение до 3 фигур (6 раундов).
    """.trimIndent()

    val PARRA_MAIN_2 = """
        2. Блок 1 (Форма): 20 раундов на определение замены формы (позиции на сетке меняются).
    """.trimIndent()

    val PARRA_MAIN_3 = """
        3. Блок 2 (Связывание): 4 обучающих и 20 зачетных раундов с цветными фигурами (определите обмен цветами).
    """.trimIndent()

    val PARRA_STAGE_CALIB2_TITLE = "КАЛИБРОВКА: 2 ФИГУРЫ"
    val PARRA_STAGE_CALIB2_BODY = """
        Запомните 2 фигуры. После паузы определите, те же ли фигуры.
        Порог: 3 из 4.
    """.trimIndent()

    val PARRA_STAGE_CALIB3_TITLE = "КАЛИБРОВКА: 3 ФИГУРЫ"
    val PARRA_STAGE_CALIB3_BODY = """
        Уровень повышен до 3 фигур. Запомните их форму.
        Порог: 5 из 6.
    """.trimIndent()

    fun parraStageShapeTitle(load: Int) = "БЛОК 1: ФОРМА ($load ФИГ.)"
    fun parraStageShapeBody(load: Int): String {
        val levelNote = if (load == 3) "Уровень 3 фигуры подтвержден." else "Рабочий уровень: 2 фигуры."
        return "$levelNote\nЗачетная серия (20 раундов). Подсказки отключены."
    }

    fun parraStageBindingTitle(load: Int) = "БЛОК 2: СВЯЗЫВАНИЕ ($load ФИГ.)"
    val PARRA_STAGE_BINDING_BODY = """
        Фигуры цветные. Следите, не поменялись ли две фигуры цветами.
        Сначала 4 обучающих раунда, затем сразу 20 зачетных.
    """.trimIndent()
}
