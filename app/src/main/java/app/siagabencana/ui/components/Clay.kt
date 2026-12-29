package app.siagabencana.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.siagabencana.ui.theme.LocalExtraColors
import app.siagabencana.ui.theme.SolidRed
import app.siagabencana.ui.theme.SolidRedDeep

/**
 * Soft shadow drawn manually in 3 stacked layers instead of an elevation
 * shadow: elevation shadows render as artifacts on software GPUs (emulator
 * swiftshader, some low-end devices).
 */
private fun Modifier.clayShadow(cornerRadius: Dp): Modifier = this.drawBehind {
    val r = cornerRadius.toPx()
    val dy = 3.dp.toPx()
    listOf(4f to 0.05f, 8f to 0.028f, 12f to 0.016f).forEach { (spreadDp, alpha) ->
        val spread = spreadDp.dp.toPx()
        drawRoundRect(
            color = Color.Black.copy(alpha = alpha),
            topLeft = Offset(-spread, -spread + dy),
            size = Size(size.width + spread * 2, size.height + spread * 2),
            cornerRadius = CornerRadius(r + spread),
        )
    }
}

/**
 * Soft "clay-lite" surface: rounded corners, 2dp border, subtle top highlight,
 * springy press feedback. Calm enough for a public-safety app.
 */
@Composable
fun ClayCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    cornerRadius: Dp = 24.dp,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color = MaterialTheme.colorScheme.outline,
    role: Role = Role.Button,
    content: @Composable BoxScope.() -> Unit,
) {
    val shape = RoundedCornerShape(cornerRadius)
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val reduceMotion = rememberReduceMotion()
    val scale by animateFloatAsState(
        targetValue = if (pressed && !reduceMotion) 0.97f else 1f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMedium),
        label = "clayPress",
    )
    val highlight = LocalExtraColors.current.clayHighlight

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clayShadow(cornerRadius)
            .background(
                brush = Brush.verticalGradient(
                    // Blend the highlight over the container colour so the card stays
                    // fully opaque even when drawn over a map.
                    listOf(highlight.compositeOver(containerColor), containerColor),
                ),
                shape = shape,
            )
            .border(BorderStroke(2.dp, borderColor), shape)
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = interaction,
                        indication = null,
                        role = role,
                        onClick = onClick,
                    )
                } else {
                    Modifier
                }
            ),
        content = content,
    )
}

enum class ClayButtonVariant { Primary, Danger, Ghost }

@Composable
fun ClayButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: ClayButtonVariant = ClayButtonVariant.Primary,
    enabled: Boolean = true,
    leading: (@Composable () -> Unit)? = null,
) {
    val colors = MaterialTheme.colorScheme
    val extras = LocalExtraColors.current
    val shape = RoundedCornerShape(18.dp)
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val reduceMotion = rememberReduceMotion()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled && !reduceMotion) 0.96f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMedium),
        label = "btnPress",
    )

    val bg: Brush
    val fg: Color
    val border: Color
    when (variant) {
        ClayButtonVariant.Primary -> {
            bg = Brush.verticalGradient(listOf(colors.primary.copy(alpha = 0.9f), colors.primary))
            fg = colors.onPrimary
            border = colors.primary
        }
        ClayButtonVariant.Danger -> {
            bg = Brush.verticalGradient(listOf(SolidRed, SolidRedDeep))
            fg = Color.White
            border = SolidRedDeep
        }
        ClayButtonVariant.Ghost -> {
            bg = Brush.verticalGradient(listOf(colors.surface, colors.surfaceVariant))
            fg = colors.primary
            border = colors.outline
        }
    }

    Box(
        modifier = modifier
            .height(56.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                alpha = if (enabled) 1f else 0.45f
            }
            .clayShadow(18.dp)
            .background(bg, shape)
            .border(BorderStroke(2.dp, border), shape)
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = 20.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (leading != null) leading()
            Text(
                text = text,
                style = MaterialTheme.typography.titleMedium,
                color = fg,
            )
        }
    }
}

/** 48dp round icon button with ripple + press scale. */
@Composable
fun ClayIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    tint: Color = MaterialTheme.colorScheme.onSurface,
    borderColor: Color = MaterialTheme.colorScheme.outline,
    enabled: Boolean = true,
    iconModifier: Modifier = Modifier,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val reduceMotion = rememberReduceMotion()
    val scale by animateFloatAsState(
        targetValue = if (pressed && !reduceMotion) 0.92f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMedium),
        label = "iconPress",
    )
    Box(
        modifier = modifier
            .size(48.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                alpha = if (enabled) 1f else 0.4f
            }
            .clip(CircleShape)
            .background(containerColor)
            .border(BorderStroke(1.5.dp, borderColor), CircleShape)
            .clickable(
                interactionSource = interaction,
                indication = androidx.compose.foundation.LocalIndication.current,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = iconModifier.size(24.dp),
        )
    }
}
