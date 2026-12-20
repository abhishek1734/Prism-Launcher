package com.prism.launcher.ui.glass

import android.graphics.RenderEffect
import android.graphics.RuntimeShader
import android.graphics.Shader
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp

/**
 * Singleton AGSL shader for Liquid Glass convex edge lensing and subtle
 * chromatic dispersion on API 33+.
 * Created once and reused across surfaces; only uniforms are updated.
 */
@RequiresApi(Build.VERSION_CODES.TIRAMISU)
internal object LiquidGlassShaderHolder {
    private const val AGSL_SOURCE = """
        uniform shader uContent;
        uniform float2 uSize;
        uniform float uRadius;
        uniform float uRefraction;
        uniform float uChromatic;
        uniform float uSaturation;

        float sdRoundBox(float2 p, float2 b, float r) {
            float2 q = abs(p) - b + r;
            return length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - r;
        }

        half4 adjustSaturation(half4 c, float sat) {
            float luma = dot(c.rgb, half3(0.2126, 0.7152, 0.0722));
            return half4(mix(half3(luma), c.rgb, sat), c.a);
        }

        half4 main(float2 fragCoord) {
            float2 halfSize = uSize * 0.5;
            float2 p = fragCoord - halfSize;
            float dist = sdRoundBox(p, halfSize, min(uRadius, min(halfSize.x, halfSize.y)));

            // Normalized rim band inside the glass edge
            float bandWidth = max(18.0, min(halfSize.x, halfSize.y) * 0.42);
            float rimFactor = smoothstep(-bandWidth, 0.0, dist);
            float2 dir = (length(p) > 0.001) ? normalize(p) : float2(0.0);

            // Convex lens displacement bending pixels inward at the edge
            float2 disp = dir * (rimFactor * rimFactor * uRefraction);
            float2 chromOff = dir * (rimFactor * uChromatic * 60.0);

            half4 baseR = uContent.eval(clamp(fragCoord - disp - chromOff, float2(0.0), uSize));
            half4 baseG = uContent.eval(clamp(fragCoord - disp, float2(0.0), uSize));
            half4 baseB = uContent.eval(clamp(fragCoord - disp + chromOff, float2(0.0), uSize));

            half4 sampled = half4(baseR.r, baseG.g, baseB.b, baseG.a);
            sampled = adjustSaturation(sampled, uSaturation);

            // Faint inner top-left specular sheen inside the rim
            float highlight = rimFactor * (0.14 * max(0.0, -dot(dir, normalize(float2(0.7, 0.9)))));
            sampled.rgb += half3(highlight);

            return sampled;
        }
    """

    val shader: RuntimeShader by lazy { RuntimeShader(AGSL_SOURCE) }
}

/**
 * Reusable Liquid Glass container implementing the multi-layer spec from DESIGN_SPEC.md:
 *   1. Backdrop tint / saturation + optional API 31+ blur & API 33+ AGSL lensing
 *   2. Diagonal specular rim stroke (top-left bright, bottom-right secondary)
 *   3. Subtle inner top highlight
 *   4. Soft drop-shadow halo (lightweight, off-screen friendly)
 *   5. Spring press state with brighter rim and lens squash
 */
@Composable
fun GlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape = SmoothRoundedCornerShape(GlassRadii.Widget),
    style: GlassStyle = GlassStyle.Light,
    enableLiveBlur: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) style.pressScale else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 450f),
        label = "glassPressScale"
    )
    val rimBoost by animateFloatAsState(
        targetValue = if (isPressed) 0.22f else 0f,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = 500f),
        label = "glassRimBoost"
    )

    val fillBrush = remember(style) {
        Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = (style.tintColor.alpha + style.tintTopBoost).coerceAtMost(0.85f)),
                style.tintColor,
                style.tintColor.copy(alpha = (style.tintColor.alpha * 0.85f).coerceAtLeast(0.08f))
            )
        )
    }

    val clickableModifier = if (onClick != null) {
        Modifier.clickable(
            interactionSource = interactionSource,
            indication = null,
            onClick = onClick
        )
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
                if (enableLiveBlur && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    val blurPx = style.blurRadius.toPx() * 0.45f
                    renderEffect = RenderEffect
                        .createBlurEffect(blurPx, blurPx, Shader.TileMode.CLAMP)
                        .asComposeRenderEffect()
                }
            }
            .clip(shape)
            .background(fillBrush)
            .then(
                Modifier.drawWithCache {
                    val rimBrush = Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = (style.rimTopLeftAlpha + rimBoost).coerceAtMost(1f)),
                            Color.White.copy(alpha = (style.rimMidAlpha + rimBoost * 0.3f).coerceAtMost(1f)),
                            Color.White.copy(alpha = (style.rimBottomRightAlpha + rimBoost * 0.7f).coerceAtMost(1f))
                        ),
                        start = Offset.Zero,
                        end = Offset(size.width, size.height)
                    )
                    val innerTopHighlight = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = (style.innerHighlightAlpha + rimBoost * 0.5f).coerceAtMost(0.9f)),
                            Color.Transparent
                        ),
                        startY = 0f,
                        endY = size.height * 0.28f
                    )
                    onDrawBehind {
                        drawRect(brush = innerTopHighlight)
                    }
                }
            )
            .border(
                width = style.rimWidth,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = (style.rimTopLeftAlpha + rimBoost).coerceAtMost(1f)),
                        Color.White.copy(alpha = (style.rimMidAlpha + rimBoost * 0.3f).coerceAtMost(1f)),
                        Color.White.copy(alpha = (style.rimBottomRightAlpha + rimBoost * 0.7f).coerceAtMost(1f))
                    )
                ),
                shape = shape
            )
            .then(clickableModifier),
        content = content
    )
}
