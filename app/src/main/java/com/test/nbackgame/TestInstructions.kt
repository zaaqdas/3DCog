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
        «Сейчас на экране будет сетка. В ней будет загораться синий квадрат. По одной клетке. Ваша задача — нажимать на кнопку «да» только когда квадрат загорится в ЦЕНТРАЛЬНОЙ клетке.
        Это пробный вариант, попробуйте его пройти.»
    """.trimIndent()

    val NBACK_1BACK_TUTORIAL = """
        Сейчас на экране будет сетка. В ней будет загораться синий квадрат. По одной клетке. Ваша задача — нажимать на кнопку «да» только когда квадрат загорится в той же клетке, что и в предыдущий раз. Есть "Тренинг", попробуйте его пройти.
    """.trimIndent()

    val NBACK_1STEP_TUTORIAL_TOP = """
        Теперь правило сложнее. Нажимайте «ДА», если квадрат загорится в той же клетке, что и две позиции назад (через одну клетку).
        Посмотрите пример:
    """.trimIndent()

    val NBACK_1STEP_TUTORIAL_BOTTOM = """
        В данном примере на четвёртой и пятой сетке мы нажимаем «ДА», так как квадрат повторяется через одну позицию. Если правило понятно — приступаем.
    """.trimIndent()

    val NBACK_2STEP_TUTORIAL_TOP = """
        Следующий уровень: нажимайте «ДА», если квадрат загорится в той же клетке, что и через две промежуточные клетки назад (2-ШАГ).
        Посмотрите пример:
    """.trimIndent()

    val NBACK_2STEP_TUTORIAL_BOTTOM = """
        В этом примере на четвёртой и на последней (шестой) сетке мы нажимаем «ДА», так как квадрат повторяется через две клетки. Если правило понятно — приступаем.
    """.trimIndent()

    val NBACK_3STEP_TUTORIAL_TOP = """
        Финальный уровень: нажимайте «ДА», если квадрат загорится в той же клетке, что и через три промежуточные клетки назад (3-ШАГ).
        Посмотрите пример:
    """.trimIndent()

    val NBACK_3STEP_TUTORIAL_BOTTOM = """
        В этом примере на пятой и на последней (шестой) сетке мы нажимаем «ДА», так как квадрат повторяется через три клетки. Если правило понятно — приступаем.
    """.trimIndent()

    fun nbackMainLevel(nParam: Int): String = when (nParam) {
        1 -> NBACK_1BACK_TUTORIAL
        2 -> NBACK_1STEP_TUTORIAL_TOP
        3 -> NBACK_2STEP_TUTORIAL_TOP
        4 -> NBACK_3STEP_TUTORIAL_TOP
        else -> {
            val skipCount = (nParam - 1).coerceAtLeast(0)
            "Нажимайте «ДА», только если позиция квадрата совпала с той, что была через $skipCount клетку(и) назад (${skipCount}-ШАГ)."
        }
    }

    // Визуальная схема-пример для 0-ШАГ (повтор подряд)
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

    // Визуальная схема-пример для 1-ШАГ (через 1 клетку)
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

    // Визуальная схема-пример для 2-ШАГ (через 2 клетки, "ДА" на последней сетке)
    @Composable
    fun NBack2StepVisualGuide() {
        val steps = listOf(
            Pair(1, false),
            Pair(5, false),
            Pair(8, false),
            Pair(1, true),
            Pair(3, false),
            Pair(8, true)
        )
        NBackGridSequenceRow(steps)
    }

    // Визуальная схема-пример для 3-ШАГ (через 3 клетки, "ДА" на последней сетке)
    @Composable
    fun NBack3StepVisualGuide() {
        val steps = listOf(
            Pair(0, false),
            Pair(4, false),
            Pair(7, false),
            Pair(2, false),
            Pair(0, true),
            Pair(4, true)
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
        Главное — запомнить порядок, и повторить после разрешающего сигнала "ПОВТОРИ" сверху экрана.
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
        Тест состоит из трёх блоков:

        • Блок 1 (калибровка): На экране появляются 2 фигуры, затем они исчезают и снова появляются. Надо определить, те ли это фигуры (если те — нажать «Не изменились») или не те (нажать «Изменились»). Из первых 4-х предъявлений надо угадать хотя бы 3. Если с заданием на 2 фигуры справились, появляются уже не 2, а 3 фигуры. Точно так же при повторном их появлении надо определить, те это фигуры или другие, нажав на «Не изменились» или на «Изменились».
    """.trimIndent()

    val PARRA_MAIN_2 = """
        • Блок 2 (формы): В зависимости от успешности в первом блоке, будут появляться только 2 или только 3 фигуры, всего 20 раз. И точно так же, как в первом блоке, при повторном появлении фигур надо определить «Изменились» или «Не изменились» они, нажав на соответствующую кнопку.
    """.trimIndent()

    val PARRA_MAIN_3 = """
        • Блок 3 (связывание): Будут предъявляться фигуры, как во втором блоке, но цветные. Надо определить, изменились или нет цвета при повторном их появлении и нажимать «Не изменились» или «Изменились».
    """.trimIndent()

    val PARRA_STAGE_CALIB2_TITLE = "БЛОК 1 (КАЛИБРОВКА): 2 ФИГУРЫ"
    val PARRA_STAGE_CALIB2_BODY = """
        Запомните 2 фигуры. После паузы определите, те же ли фигуры появились снова.
        Нажмите «Не изменились» или «Изменились». Порог: минимум 3 из 4.
    """.trimIndent()

    val PARRA_STAGE_CALIB3_TITLE = "БЛОК 1 (КАЛИБРОВКА): 3 ФИГУРЫ"
    val PARRA_STAGE_CALIB3_BODY = """
        Вы справились с 2 фигурами — теперь будут появляться 3 фигуры.
        Определите при повторном появлении, те же это фигуры или другие. Порог: 5 из 6.
    """.trimIndent()

    fun parraStageShapeTitle(load: Int) = "БЛОК 2 (ФОРМЫ): $load ФИГ."
    fun parraStageShapeBody(load: Int): String {
        val levelNote = if (load == 3) "Рабочий уровень: 3 фигуры." else "Рабочий уровень: 2 фигуры."
        return "$levelNote\nЗачётная серия: 20 предъявлений. Нажимайте «Не изменились» или «Изменились»."
    }

    fun parraStageBindingTitle(load: Int) = "БЛОК 3 (СВЯЗЫВАНИЕ): $load ФИГ."
    val PARRA_STAGE_BINDING_BODY = """
        Теперь фигуры будут цветными.
        Определите при повторном появлении, изменились ли их цвета или нет.
        Сначала 4 обучающих предъявления, затем 20 зачётных.
    """.trimIndent()
}
