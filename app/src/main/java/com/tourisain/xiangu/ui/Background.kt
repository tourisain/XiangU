package com.tourisain.xiangu.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.ImageShader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.res.imageResource
import com.kyant.backdrop.backdrops.LayerBackdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.tourisain.xiangu.R

@Composable
private fun rememberGrainBrush(): ShaderBrush {
    val grain = ImageBitmap.imageResource(R.drawable.paper_grain)
    return remember(grain) {
        ShaderBrush(ImageShader(grain, TileMode.Repeated, TileMode.Repeated))
    }
}

/**
 * One continuous limewash surface: daylight from the upper left, a soft pool of
 * stone shade low on the right, and a barely-there paper grain. The liquid-glass
 * controls refract this surface instead of sitting on separate cards.
 */
@Composable
fun AtelierBackground(
    backdrop: LayerBackdrop,
    accent: Color? = null,
    modifier: Modifier = Modifier
) {
    val grain = rememberGrainBrush()
    val wash = accent ?: Color.Transparent
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(LimeWhite)
            .layerBackdrop(backdrop)
    ) {
        Canvas(Modifier.fillMaxSize()) {
            drawRect(LimeWhite)
            drawRect(
                Brush.verticalGradient(
                    colors = listOf(LimeWhiteLight, LimeWhite, LimeWhiteDeep),
                    startY = 0f,
                    endY = size.height
                )
            )

            // The uploaded photo's softened tone becomes the room's light.
            if (wash.alpha > 0.01f) {
                drawRect(
                    Brush.verticalGradient(
                        colors = listOf(
                            wash.copy(alpha = 0.66f),
                            wash.copy(alpha = 0.29f),
                            Color.Transparent
                        ),
                        startY = 0f,
                        endY = size.height * 0.82f
                    )
                )
                val toneCenter = Offset(size.width * 0.52f, size.height * 0.12f)
                val toneRadius = size.width * 1.02f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            wash.copy(alpha = 0.48f),
                            wash.copy(alpha = 0.12f),
                            Color.Transparent
                        ),
                        center = toneCenter,
                        radius = toneRadius
                    ),
                    radius = toneRadius,
                    center = toneCenter
                )
            }

            // Daylight entering from the top left.
            val lightCenter = Offset(size.width * 0.02f, size.height * 0.06f)
            val lightRadius = size.width * 1.18f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.86f),
                        Color.White.copy(alpha = 0.22f),
                        Color.White.copy(alpha = 0f)
                    ),
                    center = lightCenter,
                    radius = lightRadius
                ),
                radius = lightRadius,
                center = lightCenter
            )

            // A breath of pale sage at the lower left.
            val sageCenter = Offset(size.width * 0.06f, size.height * 0.92f)
            val sageRadius = size.width * 0.82f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Sage.copy(alpha = 0.22f),
                        Sage.copy(alpha = 0.05f),
                        Color.Transparent
                    ),
                    center = sageCenter,
                    radius = sageRadius
                ),
                radius = sageRadius,
                center = sageCenter
            )

            // Stone shade gathering at the lower right.
            val shadeCenter = Offset(size.width * 1.04f, size.height * 0.64f)
            val shadeRadius = size.width * 0.72f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF8A8577).copy(alpha = 0.13f),
                        Color(0xFF8A8577).copy(alpha = 0.04f),
                        Color.Transparent
                    ),
                    center = shadeCenter,
                    radius = shadeRadius
                ),
                radius = shadeRadius,
                center = shadeCenter
            )

            drawRect(brush = grain, alpha = 0.22f)
        }
    }
}
