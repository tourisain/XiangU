package com.tourisain.xiangu.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.kyant.backdrop.shadow.Shadow
import com.kyant.shapes.Capsule

private val glassSpring = spring<Float>(
    dampingRatio = Spring.DampingRatioMediumBouncy,
    stiffness = 620f
)

private val pressSpring = spring<Float>(
    dampingRatio = 0.72f,
    stiffness = 760f
)

/**
 * The XiangU liquid-glass pill. It is built on Kyant0's Backdrop library
 * (vibrancy + blur + lens) and keeps the official liquid button's press-warp
 * through a graphics layer, but with a quieter limewash surface.
 */
@Composable
fun LiquidPill(
    backdrop: Backdrop,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    height: Dp = 54.dp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 26.dp),
    contentDescription: String? = null,
    content: @Composable RowScope.() -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val press by animateFloatAsState(
        targetValue = if (pressed && enabled) 1f else 0f,
        animationSpec = pressSpring,
        label = "pillPress"
    )

    Row(
        modifier = modifier
            .height(height)
            .graphicsLayer {
                val s = 1f - 0.012f * press
                scaleX = s
                scaleY = s
            }
            .drawBackdrop(
                backdrop = backdrop,
                shape = { Capsule() },
                effects = {
                    vibrancy()
                    blur(5.dp.toPx())
                    lens(16.dp.toPx(), 30.dp.toPx())
                },
                highlight = null,
                shadow = {
                    Shadow(
                        radius = 18.dp,
                        color = Color(0xFF53564A).copy(alpha = 0.16f),
                        alpha = 1f
                    )
                },
                layerBlock = {
                    translationY = -0.6.dp.toPx() * press
                },
                onDrawSurface = {
                    val r = size.height / 2f
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.14f),
                        cornerRadius = CornerRadius(r)
                    )
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.50f),
                        cornerRadius = CornerRadius(r),
                        style = Stroke(width = 0.8.dp.toPx())
                    )
                }
            )
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick
            )
            .then(
                if (contentDescription != null) {
                    Modifier.semantics { this.contentDescription = contentDescription }
                } else Modifier
            )
            .then(if (enabled) Modifier else Modifier.alpha(0.36f))
            .padding(contentPadding),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
        content = content
    )
}

/** A circular liquid-glass button for quiet icon-only actions. */
@Composable
fun LiquidCircle(
    backdrop: Backdrop,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    size: Dp = 43.dp,
    contentDescription: String? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val press by animateFloatAsState(
        targetValue = if (pressed && enabled) 1f else 0f,
        animationSpec = glassSpring,
        label = "circlePress"
    )

    Box(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                val s = 1f - 0.035f * press
                scaleX = s
                scaleY = s
            }
            .drawBackdrop(
                backdrop = backdrop,
                shape = { Capsule() },
                effects = {
                    vibrancy()
                    blur(4.dp.toPx())
                    lens(12.dp.toPx(), 23.dp.toPx())
                },
                highlight = null,
                shadow = {
                    Shadow(
                        radius = 12.dp,
                        color = Color(0xFF53564A).copy(alpha = 0.13f),
                        alpha = 1f
                    )
                },
                onDrawSurface = {
                    val r = this.size.height / 2f
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.14f),
                        cornerRadius = CornerRadius(r)
                    )
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.48f),
                        cornerRadius = CornerRadius(r),
                        style = Stroke(width = 0.8.dp.toPx())
                    )
                }
            )
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick
            )
            .then(
                if (contentDescription != null) {
                    Modifier.semantics { this.contentDescription = contentDescription }
                } else Modifier
            )
            .then(if (enabled) Modifier else Modifier.alpha(0.36f)),
        contentAlignment = Alignment.Center,
        content = content
    )
}

/** A three-option liquid-glass control. Selected state is filled with ink. */
@Composable
fun LiquidSegmented(
    backdrop: Backdrop,
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .height(44.dp)
            .drawBackdrop(
                backdrop = backdrop,
                shape = { Capsule() },
                effects = {
                    vibrancy()
                    blur(4.dp.toPx())
                    lens(12.dp.toPx(), 24.dp.toPx())
                },
                highlight = null,
                shadow = {
                    Shadow(
                        radius = 12.dp,
                        color = Color(0xFF53564A).copy(alpha = 0.11f),
                        alpha = 1f
                    )
                },
                onDrawSurface = {
                    val r = this.size.height / 2f
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.14f),
                        cornerRadius = CornerRadius(r)
                    )
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.48f),
                        cornerRadius = CornerRadius(r),
                        style = Stroke(width = 0.8.dp.toPx())
                    )
                }
            )
            .padding(3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        options.forEachIndexed { index, option ->
            val selected = index == selectedIndex
            val labelColor by animateColorAsState(
                targetValue = if (selected) LimeWhiteLight else Secondary,
                animationSpec = tween(220),
                label = "segmentColor"
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(Capsule())
                    .background(if (selected) Ink else Color.Transparent)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        role = Role.RadioButton,
                        onClick = { onSelect(index) }
                    ),
                contentAlignment = Alignment.Center
            ) {
                BasicText(
                    text = option,
                    style = T.segmented.copy(
                        color = labelColor,
                        fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal
                    )
                )
            }
        }
    }
}

/** A soft press tint for editorial rows, with no ripple. */
@Composable
fun Pressable(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: androidx.compose.ui.graphics.Shape = RoundedCornerShape(14.dp),
    content: @Composable () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val tint by animateFloatAsState(
        targetValue = if (pressed && enabled) 1f else 0f,
        animationSpec = spring(stiffness = 900f),
        label = "pressTint"
    )
    Box(
        modifier = modifier
            .background(Color.Black.copy(alpha = 0.032f * tint), shape)
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = enabled,
                onClick = onClick
            )
    ) {
        content()
    }
}
