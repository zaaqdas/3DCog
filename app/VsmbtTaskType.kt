package com.test.nbackgame

import androidx.compose.ui.graphics.Color

enum class VsmbtTaskType { SHAPE_ONLY, COLOR_ONLY, BINDING }
enum class VsmbtStage { FIXATION, STUDY, RETENTION, TEST_DISPLAY }
data class VsmbtItem(val shape: String, val color: Color)
