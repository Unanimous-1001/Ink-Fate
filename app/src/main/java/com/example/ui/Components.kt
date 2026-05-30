package com.example.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CinnabarRed
import com.example.ui.theme.ImperialGold
import com.example.ui.theme.InkBlack
import com.example.ui.theme.InkCharcoal

/**
 * Draws procedural hand-brushed ink splatters in the background of any modifier
 */
fun Modifier.drawSumiSplatters(color: Color = Color(0xFF1E1E1E), count: Int = 5) = this.drawBehind {
    val random = java.util.Random(42) // Constant seed so it doesn't flicker on recomposition
    val w = size.width
    val h = size.height
    
    if (w <= 0f || h <= 0f) return@drawBehind
    
    repeat(count) {
        val cx = random.nextFloat() * w
        val cy = random.nextFloat() * h
        val radius = 6f + random.nextFloat() * 18f
        
        // Draw primary blob
        drawCircle(
            color = color.copy(alpha = 0.08f),
            radius = radius,
            center = Offset(cx, cy)
        )
        
        // Draw secondary smaller splashes around it to make it look organic
        repeat(3) { i ->
            val angle = (i * 120 + random.nextInt(40)) * Math.PI / 180
            val distance = radius * (1.1f + random.nextFloat() * 0.4f)
            val scx = cx + (distance * Math.cos(angle)).toFloat()
            val scy = cy + (distance * Math.sin(angle)).toFloat()
            drawCircle(
                color = color.copy(alpha = 0.05f),
                radius = radius * 0.3f,
                center = Offset(scx, scy)
            )
        }
    }
}

/**
 * Draws a hand-brushed irregular horizontal line
 */
@Composable
fun SumoBrushDivider(
    modifier: Modifier = Modifier,
    color: Color = CinnabarRed.copy(alpha = 0.7f),
    strokeWidth: Float = 6f
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(14.dp)
    ) {
        val w = size.width
        val h = size.height
        val midY = h / 2
        
        val path = Path().apply {
            moveTo(0f, midY)
            
            // Generate a natural-looking wave with varying heights
            val segments = 24
            val segmentWidth = w / segments
            
            for (i in 1..segments) {
                val x = i * segmentWidth
                // Irregular hand-drawn variations
                val yOffset = if (i == segments) 0f else (Math.sin(i * 1.5) * 4f).toFloat() + (Math.random().toFloat() * 1.5f - 0.75f)
                val cx1 = x - (segmentWidth / 2)
                val cy1 = midY + yOffset * 1.5f
                
                quadraticTo(cx1, cy1, x, midY + yOffset)
            }
        }
        
        drawPath(
            path = path,
            color = color,
            style = Stroke(width = strokeWidth)
        )
        
        // Add subtle ink particles near the stroke to feel brushed
        drawCircle(color = color.copy(alpha = 0.4f), radius = 2.5f, center = Offset(w * 0.25f, midY + 4f))
        drawCircle(color = color.copy(alpha = 0.4f), radius = 1.8f, center = Offset(w * 0.7f, midY - 3f))
    }
}

/**
 * A beautiful traditional Chinese or Korean cinnabar red seal stamp
 */
@Composable
fun CinnabarSeal(
    text: String,
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    square: Boolean = true
) {
    Box(
        modifier = modifier
            .size(size)
            .drawBehind {
                val s = this.size.width
                val strokeW = s * 0.08f
                
                if (square) {
                    // Traditional square stamp border with slightly rounded, rough edges
                    drawRoundRect(
                        color = CinnabarRed,
                        topLeft = Offset(strokeW/2, strokeW/2),
                        size = Size(s - strokeW, s - strokeW),
                        cornerRadius = CornerRadius(s * 0.12f),
                        style = Stroke(width = strokeW)
                    )
                    // Fill background with soft translucent red to feel stamped on parchment
                    drawRoundRect(
                        color = CinnabarRed.copy(alpha = 0.12f),
                        topLeft = Offset(strokeW, strokeW),
                        size = Size(s - strokeW * 2, s - strokeW * 2),
                        cornerRadius = CornerRadius(s * 0.1f)
                    )
                } else {
                    // Circular seal stamp
                    drawCircle(
                        color = CinnabarRed,
                        radius = (s - strokeW) / 2,
                        center = Offset(s / 2, s / 2),
                        style = Stroke(width = strokeW)
                    )
                    drawCircle(
                        color = CinnabarRed.copy(alpha = 0.12f),
                        radius = (s - strokeW * 2) / 2,
                        center = Offset(s / 2, s / 2)
                    )
                }
            },
        contentAlignment = Alignment.Center
    ) {
        // Red, stylized calligraphy text matching traditional seals
        Text(
            text = text,
            color = CinnabarRed,
            fontSize = (size.value * 0.45f).sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Serif,
            fontStyle = FontStyle.Normal,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(2.dp)
        )
    }
}

/**
 * Exquisite calligraphy card frame with fine gold scroll edges and ink elements
 */
@Composable
fun SumiScrollCard(
    modifier: Modifier = Modifier,
    borderColor: Color = ImperialGold.copy(alpha = 0.6f),
    backgroundColor: Color = CardBackgroundAlpha,
    goldGuilds: Boolean = true,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(backgroundColor)
            .border(1.dp, InkCharcoal, RoundedCornerShape(8.dp))
            .drawBehind {
                if (goldGuilds) {
                    val w = size.width
                    val h = size.height
                    // Draw fine imperial gold border guidelines
                    drawRoundRect(
                        color = borderColor,
                        topLeft = Offset(4.dp.toPx(), 4.dp.toPx()),
                        size = Size(w - 8.dp.toPx(), h - 8.dp.toPx()),
                        cornerRadius = CornerRadius(4.dp.toPx()),
                        style = Stroke(width = 1.dp.toPx())
                    )
                }
            }
            .padding(14.dp),
        content = content
    )
}

val CardBackgroundAlpha = Color(0xFF121212) // Slate-dark parchment texture for the scrolls
