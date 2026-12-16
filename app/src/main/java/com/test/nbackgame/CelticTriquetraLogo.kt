package com.test.nbackgame

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.nbackgame.R
import com.test.nbackgame.ui.theme.CogLightBlue

@Composable
fun CelticTriquetraLogo(
    modifier: Modifier = Modifier,
    size: Dp = 30.dp,
    color: Color = CogLightBlue,
    cutoutColor: Color = Color.Transparent
) {
    // Превращаем белый фон картинки в прозрачный, а чёрный контур трилистника окрашиваем в заданный цвет
    val tintMatrix = remember(color) {
        val r = color.red
        val g = color.green
        val b = color.blue
        ColorFilter.colorMatrix(
            ColorMatrix(
                floatArrayOf(
                    0f, 0f, 0f, 0f, r * 255f,
                    0f, 0f, 0f, 0f, g * 255f,
                    0f, 0f, 0f, 0f, b * 255f,
                    -0.33f, -0.33f, -0.33f, 0f, 255f
                )
            )
        )
    }

    Image(
        painter = painterResource(id = R.drawable.triquetra),
        contentDescription = "Логотип 3D-Cog",
        contentScale = ContentScale.Fit,
        colorFilter = tintMatrix,
        modifier = modifier.size(size)
    )
}
