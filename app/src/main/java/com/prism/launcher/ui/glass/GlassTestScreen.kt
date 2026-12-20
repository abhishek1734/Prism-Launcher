package com.prism.launcher.ui.glass

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.BrightnessHigh
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Milestone 2 test screen displaying all [GlassSurface] variants
 * (Light, Dark, Tinted, Clear) and [SmoothRoundedCornerShape] shapes
 * over a high-contrast colorful backdrop for side-by-side comparison.
 */
@Composable
fun GlassTestScreen(
    onClose: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        // High-contrast synthetic backdrop to test glass tint, rim & refraction
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF0F2027),
                        Color(0xFF203A43),
                        Color(0xFF2C5364)
                    )
                )
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFE94057), Color.Transparent),
                    center = Offset(size.width * 0.18f, size.height * 0.22f),
                    radius = size.width * 0.55f
                ),
                radius = size.width * 0.55f,
                center = Offset(size.width * 0.18f, size.height * 0.22f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF00C6FF), Color.Transparent),
                    center = Offset(size.width * 0.85f, size.height * 0.35f),
                    radius = size.width * 0.6f
                ),
                radius = size.width * 0.6f,
                center = Offset(size.width * 0.85f, size.height * 0.35f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF7B2FF7), Color.Transparent),
                    center = Offset(size.width * 0.3f, size.height * 0.78f),
                    radius = size.width * 0.65f
                ),
                radius = size.width * 0.65f,
                center = Offset(size.width * 0.3f, size.height * 0.78f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFF2994A), Color.Transparent),
                    center = Offset(size.width * 0.88f, size.height * 0.85f),
                    radius = size.width * 0.45f
                ),
                radius = size.width * 0.45f,
                center = Offset(size.width * 0.88f, size.height * 0.85f)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "GlassSurface Lab",
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Milestone 2 · Light, Dark, Tinted, Clear",
                        color = Color.White.copy(alpha = 0.75f),
                        fontSize = 13.sp
                    )
                }
                GlassSurface(
                    shape = CircleShape,
                    style = GlassStyle.Dark,
                    onClick = onClose,
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Light vs Dark Widgets
            VariantLabel("Light Glass · SmoothRoundedCornerShape(30.dp)")
            GlassSurface(
                shape = SmoothRoundedCornerShape(GlassRadii.Widget),
                style = GlassStyle.Light,
                onClick = {},
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("28°", color = Color.White, fontSize = 42.sp, fontWeight = FontWeight.Light)
                        Text("Tap to test spring press", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
                    }
                    Icon(
                        imageVector = Icons.Rounded.WbSunny,
                        contentDescription = null,
                        tint = Color(0xFFFFD60A),
                        modifier = Modifier.size(34.dp)
                    )
                }
            }

            VariantLabel("Dark Glass · Media / Control Card")
            GlassSurface(
                shape = SmoothRoundedCornerShape(GlassRadii.MediaCard),
                style = GlassStyle.Dark,
                onClick = {},
                modifier = Modifier
                    .fillMaxWidth()
                    .height(92.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GlassSurface(
                        shape = SmoothRoundedCornerShape(GlassRadii.Artwork),
                        style = GlassStyle.Tinted(Color(0xFF5E5CE6)),
                        modifier = Modifier.size(56.dp)
                    ) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.PlayArrow, null, tint = Color.White)
                        }
                    }
                    Spacer(Modifier.width(14.dp))
                    Column {
                        Text("GlassLauncher Preview", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                        Text("Dark Liquid Glass · 1.0 dp rim", color = Color.White.copy(alpha = 0.7f), fontSize = 12.5.sp)
                    }
                }
            }

            // Circle Buttons (Control Center size: 74 dp)
            VariantLabel("Circle Buttons (74 dp) · Light / Dark / Tinted / Clear")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                val circles = listOf(
                    Triple(Icons.Rounded.Wifi, GlassStyle.Tinted(Color(0xFF0A84FF)), "Tinted"),
                    Triple(Icons.Rounded.Bluetooth, GlassStyle.Light, "Light"),
                    Triple(Icons.Rounded.FlashlightOn, GlassStyle.Dark, "Dark"),
                    Triple(Icons.Rounded.BrightnessHigh, GlassStyle.Clear, "Clear")
                )
                circles.forEach { (icon, style, _) ->
                    GlassSurface(
                        shape = CircleShape,
                        style = style,
                        onClick = {},
                        modifier = Modifier.size(72.dp)
                    ) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Icon(icon, null, tint = Color.White, modifier = Modifier.size(28.dp))
                        }
                    }
                }
            }

            // Pill Buttons (Focus style)
            VariantLabel("Capsule Pills (74 dp height)")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                GlassSurface(
                    shape = CircleShape,
                    style = GlassStyle.Clear,
                    onClick = {},
                    modifier = Modifier
                        .weight(1f)
                        .height(68.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Bedtime, null, tint = Color.White, modifier = Modifier.size(24.dp))
                        Spacer(Modifier.width(10.dp))
                        Text("Focus", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
                GlassSurface(
                    shape = CircleShape,
                    style = GlassStyle.Tinted(Color(0xFF30D158)),
                    onClick = {},
                    modifier = Modifier
                        .weight(1f)
                        .height(68.dp)
                ) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Tinted Pill", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            // Squircle Icon Comparison
            VariantLabel("SmoothRoundedCornerShape(15.dp) Icon Squircles")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                listOf(GlassStyle.Light, GlassStyle.Dark, GlassStyle.Tinted(), GlassStyle.Clear).forEach { style ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        GlassSurface(
                            shape = SmoothRoundedCornerShape(GlassRadii.IconSquircle),
                            style = style,
                            onClick = {},
                            modifier = Modifier.size(60.dp)
                        ) {}
                        Spacer(Modifier.height(6.dp))
                        Text(style.name, color = Color.White.copy(alpha = 0.85f), fontSize = 11.5.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun VariantLabel(text: String) {
    Text(
        text = text,
        color = Color.White.copy(alpha = 0.72f),
        fontSize = 12.sp,
        fontWeight = FontWeight.Medium,
        modifier = Modifier.padding(top = 4.dp)
    )
}
