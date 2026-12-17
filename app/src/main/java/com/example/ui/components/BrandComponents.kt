package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.InterFamily
import com.example.ui.theme.LocalAmColors
import com.example.ui.theme.PlusJakartaSansFamily

/**
 * Subtle dark atmospheric backdrop matching the reference screenshot:
 * restrained dark curved arcs and muted indigo depth without neon glow or rainbow gradients.
 */
@Composable
fun AmAtmosphericBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val amColors = LocalAmColors.current
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(amColors.background)
    ) {
        if (amColors.isDark) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                // Subtle deep indigo ambient behind hero/center
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0x208065E8),
                            Color(0x0A4B389B),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.5f, h * 0.34f),
                        radius = w * 0.95f
                    ),
                    radius = w * 0.95f,
                    center = Offset(w * 0.5f, h * 0.34f)
                )

                // Subtle top-right sweeping arc ribbon matching reference background
                drawArc(
                    color = Color(0x168065E8),
                    startAngle = 120f,
                    sweepAngle = 155f,
                    useCenter = false,
                    topLeft = Offset(w * 0.48f, h * 0.06f),
                    size = Size(w * 0.85f, w * 0.85f),
                    style = Stroke(width = w * 0.055f, cap = StrokeCap.Round)
                )

                drawArc(
                    color = Color(0x108065E8),
                    startAngle = 125f,
                    sweepAngle = 140f,
                    useCenter = false,
                    topLeft = Offset(w * 0.58f, h * 0.11f),
                    size = Size(w * 0.66f, w * 0.66f),
                    style = Stroke(width = w * 0.032f, cap = StrokeCap.Round)
                )

                // Subtle bottom-right diagonal band
                drawLine(
                    color = Color(0x148065E8),
                    start = Offset(w * 0.72f, h * 1.02f),
                    end = Offset(w * 1.05f, h * 0.86f),
                    strokeWidth = w * 0.065f
                )
            }
        }
        content()
    }
}

/**
 * Original minimalist AM GENERATOR emblem (not the Alight Motion logo).
 */
@Composable
fun AmLogoMark(
    modifier: Modifier = Modifier,
    size: Dp = 52.dp
) {
    val amColors = LocalAmColors.current
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(14.dp))
            .background(amColors.logoSurface)
            .border(1.dp, amColors.iconContainerBorder, RoundedCornerShape(14.dp)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(6.dp)) {
            val s = this.size.minDimension
            val strokeOuter = s * 0.11f
            val strokeInner = s * 0.065f

            drawArc(
                color = Color(0xFF8065E8),
                startAngle = -140f,
                sweepAngle = 250f,
                useCenter = false,
                topLeft = Offset(s * 0.08f, s * 0.08f),
                size = Size(s * 0.84f, s * 0.84f),
                style = Stroke(width = strokeOuter, cap = StrokeCap.Round)
            )
            drawArc(
                color = Color(0xFF9F88FF),
                startAngle = -35f,
                sweepAngle = 175f,
                useCenter = false,
                topLeft = Offset(s * 0.17f, s * 0.17f),
                size = Size(s * 0.66f, s * 0.66f),
                style = Stroke(width = strokeInner, cap = StrokeCap.Round)
            )
        }
        Text(
            text = "AM",
            fontFamily = PlusJakartaSansFamily,
            fontWeight = FontWeight.ExtraBold,
            fontStyle = FontStyle.Italic,
            fontSize = (size.value * 0.30f).sp,
            color = Color(0xFFE7E1FF),
            letterSpacing = (-0.8).sp
        )
    }
}

@Composable
fun AmBrandHeader(
    modifier: Modifier = Modifier
) {
    val amColors = LocalAmColors.current
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Start
    ) {
        AmLogoMark(size = 52.dp)
        Spacer(modifier = Modifier.width(14.dp))
        Box(
            modifier = Modifier
                .width(1.dp)
                .height(42.dp)
                .background(amColors.border)
        )
        Spacer(modifier = Modifier.width(14.dp))
        Column(verticalArrangement = Arrangement.Center) {
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(color = amColors.primaryText)) {
                        append("AM ")
                    }
                    withStyle(SpanStyle(color = amColors.primaryAccent)) {
                        append("GENERATOR")
                    }
                },
                fontFamily = PlusJakartaSansFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                letterSpacing = 0.2.sp
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "B Y   L V N G",
                fontFamily = InterFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 11.5.sp,
                letterSpacing = 2.4.sp,
                color = amColors.primaryText.copy(alpha = 0.86f)
            )
        }
    }
}

@Composable
fun AmBrandFooter(
    modifier: Modifier = Modifier
) {
    val amColors = LocalAmColors.current
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(0.84f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            HorizontalDivider(
                modifier = Modifier.weight(1f),
                thickness = 1.dp,
                color = amColors.border.copy(alpha = 0.7f)
            )
            Text(
                text = "A M   G E N E R A T O R",
                style = MaterialTheme.typography.labelSmall,
                color = amColors.mutedText,
                modifier = Modifier.padding(horizontal = 14.dp)
            )
            HorizontalDivider(
                modifier = Modifier.weight(1f),
                thickness = 1.dp,
                color = amColors.border.copy(alpha = 0.7f)
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Lock,
                contentDescription = null,
                tint = amColors.mutedText,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = stringResource(R.string.footer_tagline),
                fontFamily = InterFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 13.sp,
                color = amColors.secondaryText
            )
        }
    }
}
