package com.test.nbackgame

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nbackgame.BuildConfig
import com.test.nbackgame.ui.theme.*

enum class ClientODocSection(val title: String) {
    ABOUT("О программе"),
    TESTS_DESCRIPTION("Описание тестов"),
    EXPLANATORY_NOTE("Пояснительная записка")
}

object ClientODocsContent {

    val ABOUT_TEXT_CLIENT_O = """
        Программа создана для к.м.н. В.Г. Объедков, БГМУ, г. Минск.

        Программно-методический комплекс «3D-Cog» предназначен для стандартизированного нейрокогнитивного тестирования зрительно-пространственной рабочей памяти, объёма кратковременного удержания и процессов связывания зрительных признаков на планшетных устройствах под управлением ОС Android.
    """.trimIndent()

    val ABOUT_TEXT_CLIENT_A = """
        Программа создана при БГМУ, г. Минск.

        Программно-методический комплекс «3D-Cog» предназначен для стандартизированного нейрокогнитивного тестирования зрительно-пространственной рабочей памяти, объёма кратковременного удержания и процессов связывания зрительных признаков на планшетных устройствах под управлением ОС Android.
    """.trimIndent()

    val TESTS_DESCRIPTION_TEXT = """
        1. ПРОСТРАНСТВЕННЫЙ ТЕСТ РАБОЧЕЙ ПАМЯТИ (SPATIAL N-BACK)
        • Назначение: оценка объёма и скорости обновления зрительно-пространственной рабочей памяти, устойчивости внимания и тормозного контроля.
        • Методика: на сетке 3×3 поочерёдно загораются квадраты. Испытуемый нажимает «ДА» при совпадении позиции с целевым правилом:
          – Разминка (Центр): нажатие при появлении квадрата в центральной клетке (6 показов, порог ≥ 5/6).
          – 0-ШАГ: совпадение с непосредственно предыдущим показом (повтор подряд).
          – 1-ШАГ / 2-ШАГ / 3-ШАГ: совпадение через 1, 2 или 3 промежуточных показа соответственно. Переход на следующий уровень открывается при индексе чувствительности d' ≥ 2.0.
        • Показатели: индекс чувствительности (d'), общая точность (%), попадания (HR, %), ложные тревоги (FA, %), среднее время реакции (RT, мс), коэффициент вариативности реакции (CV), пропуски и ложные нажатия.

        2. ТЕСТ ПРОСТРАНСТВЕННОГО ОХВАТА КОРСИ (CORSI BLOCK-TAPPING TEST)
        • Назначение: оценка объёма кратковременной зрительно-пространственной памяти (прямой порядок) и исполнительного компонента рабочей памяти / мысленной манипуляции (обратный порядок).
        • Методика: на экране поочерёдно подсвечивается цепочка кубиков. После появления команды «ПОВТОРИ» испытуемый воспроизводит последовательность сначала в прямом, затем в обратном порядке. Применяется протокол Кессельса (по 2 попытки на каждую длину цепочки; таймаут ответа — 5 секунд).
        • Показатели: максимальная длина цепочки (Span), интегральный балл Кессельса, общее число верных цепочек, среднее время поиска (RT, мс), профиль ошибок (персеверации, пропуски элементов, нарушения порядка).

        3. ТЕСТ ЗРИТЕЛЬНОГО СВЯЗЫВАНИЯ ПРИЗНАКОВ ПАРРА (VSMBT)
        • Назначение: оценка способности к удержанию в кратковременной памяти как отдельных признаков объектов (форма), так и их интегрированных комбинаций (форма + цвет).
        • Методика:
          – Калибровка: подбор индивидуальной нагрузки (2 или 3 фигуры; повышение до 3 фигур при точности ≥ 3/4).
          – Блок 1 (Форма): 20 раундов на распознавание изменения формы монохромных фигур при смене их пространственных позиций.
          – Блок 2 (Связывание): 4 обучающих и 20 зачётных раундов с цветными фигурами на выявление перекрёстного обмена цветами между формами.
        • Показатели: индекс чувствительности (d'), общая точность (%), попадания (HR, %), правильные отклонения (CR, %), среднее время реакции (RT, мс), ошибки формы и специфические ошибки связывания (форма + цвет).
    """.trimIndent()

    val EXPLANATORY_NOTE_TEXT = """
        1. НАЗНАЧЕНИЕ И ОБЛАСТЬ ПРИМЕНЕНИЯ
        Комплекс «3D-Cog» разработан для проведения клинических и научных исследований когнитивных функций с высокой воспроизводимостью стимульного материала и автоматизированным протоколированием результатов.

        2. ТЕХНИЧЕСКАЯ СТАНДАРТИЗАЦИЯ И ТОЧНОСТЬ ИЗМЕРЕНИЙ
        • Хронометрия: все замеры времени реакции (RT) выполняются по аппаратному монотонному таймеру (SystemClock.elapsedRealtime()), что исключает искажения от синхронизации системных часов или фоновых процессов ОС.
        • Условия предъявления: интерфейс зафиксирован в альбомной ориентации; во время выполнения заданий блокируется переход экрана в спящий режим и исключается случайный выход кнопкой «Назад».
        • Валидация протоколов: в тесте N-Back реализованы предварительная разминка и опциональный тренинг; в тесте Корси ввод строго заблокирован до завершения демонстрации цепочки и появления сигнала «ПОВТОРИ»; в тесте Парра применяется предварительная калибровка нагрузки.

        3. ХРАНЕНИЕ И ЭКСПОРТ ДАННЫХ
        • Локальная база данных: результаты всех попыток сохраняются в изолированном хранилище на устройстве с привязкой к профилю испытуемого (имя, пол, возраст).
        • Экспорт для статистики: выгрузка осуществляется в формат CSV (кодировка UTF-8, десятичный разделитель — точка) для прямого импорта в Excel, SPSS, Statistica и R без потери точности дробных метрик (d', CV).
    """.trimIndent()

    fun getBody(section: ClientODocSection): String = when (section) {
        ClientODocSection.ABOUT -> if (BuildConfig.IS_CLIENT_O) ABOUT_TEXT_CLIENT_O else ABOUT_TEXT_CLIENT_A
        ClientODocSection.TESTS_DESCRIPTION -> TESTS_DESCRIPTION_TEXT
        ClientODocSection.EXPLANATORY_NOTE -> EXPLANATORY_NOTE_TEXT
    }
}

@Composable
fun ClientODocDialog(
    section: ClientODocSection,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CogSurface,
        modifier = Modifier
            .widthIn(max = 760.dp)
            .fillMaxWidth()
            .border(1.dp, CogBorder, RoundedCornerShape(12.dp)),
        title = {
            Text(
                text = section.title.uppercase(),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = CogLightBlue
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 360.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(end = 4.dp)
            ) {
                Text(
                    text = ClientODocsContent.getBody(section),
                    style = MaterialTheme.typography.bodyMedium,
                    lineHeight = 21.sp,
                    color = CogTextPrimary
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = "ЗАКРЫТЬ",
                    style = MaterialTheme.typography.labelLarge,
                    color = CogTextPrimary
                )
            }
        }
    )
}
