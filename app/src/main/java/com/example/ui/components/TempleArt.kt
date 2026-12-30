package com.example.ui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.ui.theme.DarkBrown
import com.example.ui.theme.LampFlame
import com.example.ui.theme.LampGold
import com.example.ui.theme.MangoLeaf
import com.example.ui.theme.Marigold
import com.example.ui.theme.MarigoldDeep
import com.example.ui.theme.SanctumDark
import com.example.ui.theme.SoftGold
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/*
 * The drawings of the temple pages. Each one shows a number: burning lamps are chapters read,
 * open flowers are malas, the moon is the tithi and lit bells are reminders.
 */

/** A wall niche for a lamp, with the pointed and scalloped arch of a wada or temple. */
object NicheShape : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val w = size.width
        val spring = w * 0.42f // where the arch begins
        val r = w * 0.06f
        return Outline.Generic(Path().apply {
            moveTo(0f, size.height - r)
            lineTo(0f, spring)
            cubicTo(0f, spring * 0.72f, w * 0.06f, spring * 0.52f, w * 0.17f, spring * 0.5f)
            cubicTo(w * 0.17f, spring * 0.26f, w * 0.29f, spring * 0.18f, w * 0.38f, spring * 0.2f)
            cubicTo(w * 0.42f, spring * 0.08f, w * 0.47f, spring * 0.05f, w * 0.5f, 0f)
            cubicTo(w * 0.53f, spring * 0.05f, w * 0.58f, spring * 0.08f, w * 0.62f, spring * 0.2f)
            cubicTo(w * 0.71f, spring * 0.18f, w * 0.83f, spring * 0.26f, w * 0.83f, spring * 0.5f)
            cubicTo(w * 0.94f, spring * 0.52f, w, spring * 0.72f, w, spring)
            lineTo(w, size.height - r)
            quadraticTo(w, size.height, w - r, size.height)
            lineTo(r, size.height)
            quadraticTo(0f, size.height, 0f, size.height - r)
            close()
        })
    }
}

/** An oil lamp. [width] is the width of its bowl and [base] the point it stands on. */
fun DrawScope.lamp(base: Offset, width: Float, lit: Boolean, flicker: Float = 1f) {
    val bowlTop = base.y - width * 0.42f
    if (lit) {
        val glow = Offset(base.x, bowlTop - width * 0.35f)
        drawCircle(
            Brush.radialGradient(listOf(LampFlame.copy(alpha = 0.55f), Color.Transparent), glow, width * 1.25f * flicker),
            width * 1.25f * flicker, glow
        )
    }
    drawPath(Path().apply {
        moveTo(base.x - width / 2, bowlTop)
        quadraticTo(base.x - width * 0.38f, base.y, base.x, base.y)
        quadraticTo(base.x + width * 0.38f, base.y, base.x + width / 2, bowlTop)
        close()
    }, if (lit) Color(0xFFD9792B) else Color(0xFFB07A50))
    if (lit) {
        flame(Offset(base.x, bowlTop), width * 0.42f, width * 0.95f * flicker, LampFlame)
        flame(Offset(base.x, bowlTop), width * 0.2f, width * 0.5f * flicker, Color(0xFFFFF3C4))
    }
}

private fun DrawScope.flame(foot: Offset, width: Float, height: Float, color: Color) = drawPath(Path().apply {
    moveTo(foot.x, foot.y - height)
    cubicTo(foot.x + width * 0.3f, foot.y - height * 0.6f, foot.x + width * 0.75f, foot.y - height * 0.2f, foot.x, foot.y)
    cubicTo(foot.x - width * 0.75f, foot.y - height * 0.2f, foot.x - width * 0.3f, foot.y - height * 0.6f, foot.x, foot.y - height)
    close()
}, color)

/**
 * The deepmala, the stone lamp tower in front of temples in Maharashtra. Its six rings hold
 * 6 + 5 + 4 + 3 + 2 + 1 = 21 lamps, one for each chapter, from the bottom left to the top.
 */
fun DrawScope.deepmala(read: Set<Int>, flicker: Float = 1f) {
    val rings = 6
    val plinth = size.height * 0.07f
    val step = (size.height - plinth) / (rings + 0.55f)
    val center = size.width / 2
    val unit = minOf(size.width / 7.4f, step * 0.95f)
    fun half(level: Float) = unit * (0.75f + (rings - level) * 0.2f)

    val stone = Brush.horizontalGradient(
        listOf(Color(0xFF4A2A1A), Color(0xFF8A5A3A), Color(0xFF5B3522)), center - half(0f), center + half(0f)
    )
    val bottom = size.height - plinth
    drawRect(stone, Offset(center - unit * 3.5f, bottom), Size(unit * 7f, plinth / 2))
    drawRect(stone, Offset(center - unit * 3.1f, bottom - plinth / 2), Size(unit * 6.2f, plinth / 2))
    drawPath(Path().apply {
        moveTo(center - half(0f), bottom)
        lineTo(center - half(6f), bottom - step * 5.6f)
        lineTo(center + half(6f), bottom - step * 5.6f)
        lineTo(center + half(0f), bottom)
        close()
    }, stone)

    var chapter = 0
    for (ring in 0 until rings) {
        val lamps = rings - ring
        val shelf = bottom - step * (ring + 0.38f)
        val reach = unit * lamps / 2f + unit * 0.12f
        drawRoundRect(
            Color(0xFF9C6A45), Offset(center - reach, shelf), Size(reach * 2, step * 0.1f),
            androidx.compose.ui.geometry.CornerRadius(step * 0.05f)
        )
        repeat(lamps) { i ->
            lamp(Offset(center + (i - (lamps - 1) / 2f) * unit, shelf), unit * 0.6f, chapter in read, flicker)
            chapter++
        }
    }
}

/** A marigold. It is a bud at 0 and opens ring by ring; at 1 it is in full bloom. */
fun DrawScope.marigold(center: Offset, radius: Float, open: Float) {
    if (open <= 0f) {
        drawCircle(MangoLeaf, radius * 0.26f, center)
        drawCircle(MarigoldDeep, radius * 0.13f, center - Offset(0f, radius * 0.16f))
        return
    }
    val rings = 1 + (open.coerceAtMost(1f) * 2.99f).toInt().coerceAtMost(2) + if (open >= 1f) 1 else 0
    for (ring in rings downTo 1) {
        val reach = radius * (0.3f + 0.175f * ring)
        val petals = 5 + ring * 3
        val color = if (ring % 2 == 0) MarigoldDeep else Marigold
        repeat(petals) { i ->
            val angle = 2 * PI.toFloat() * (i + ring * 0.5f) / petals
            drawCircle(color, reach * 0.34f, center + Offset(cos(angle), sin(angle)) * (reach * 0.7f))
        }
        drawCircle(color, reach * 0.66f, center)
    }
    drawCircle(SoftGold, radius * 0.17f, center)
}

/** One string of a toran: a sagging thread with mango leaves between the places for flowers. */
fun DrawScope.toranString(y: Float, sag: Float, places: Int, thread: Color, leaves: Boolean = true) {
    val cell = size.width / places
    drawPath(Path().apply {
        moveTo(0f, y)
        quadraticTo(size.width / 2, y + sag * 2, size.width, y)
    }, thread, style = Stroke(1.5.dp.toPx(), cap = StrokeCap.Round))
    if (leaves) for (i in 0..places) {
        val x = cell * i
        val top = toranY(x / size.width, y, sag)
        drawPath(Path().apply {
            moveTo(x, top)
            quadraticTo(x + cell * 0.13f, top + cell * 0.22f, x, top + cell * 0.46f)
            quadraticTo(x - cell * 0.13f, top + cell * 0.22f, x, top)
            close()
        }, MangoLeaf)
    }
}

/** The height of the string of [toranString] at [part] of its width, from 0 to 1. */
fun toranY(part: Float, y: Float, sag: Float): Float = y + 4 * sag * part * (1 - part)

/** The moon as it looks on a tithi: 15 is full, 30 is new, and it is lit on the right while it grows. */
fun DrawScope.moon(center: Offset, radius: Float, tithi: Int, lit: Color = Color(0xFFFFF1CC), dark: Color = Color(0xFF39345A)) {
    drawCircle(
        Brush.radialGradient(listOf(lit.copy(alpha = 0.28f), Color.Transparent), center, radius * 1.7f),
        radius * 1.7f, center
    )
    drawCircle(dark, radius, center)
    val angle = tithi * 12f * PI.toFloat() / 180f
    val growing = tithi <= 15
    val edge = if (growing) cos(angle) else -cos(angle)
    val steps = 40
    drawPath(Path().apply {
        for (i in 0..steps) {
            val y = -1f + 2f * i / steps
            val x = sqrt(1 - y * y) * if (growing) 1 else -1
            val point = center + Offset(x, y) * radius
            if (i == 0) moveTo(point.x, point.y) else lineTo(point.x, point.y)
        }
        for (i in steps downTo 0) {
            val y = -1f + 2f * i / steps
            val point = center + Offset(sqrt(1 - y * y) * edge, y) * radius
            lineTo(point.x, point.y)
        }
        close()
    }, lit)
}

/** A brass temple bell on its chain, hanging from [top] and turned by [swing] degrees. */
fun DrawScope.bell(top: Offset, height: Float, on: Boolean, swing: Float = 0f) = rotate(swing, top) {
    val brass = if (on) SoftGold else Color(0xFF8D6A4A)
    val shade = if (on) Color(0xFFC9861F) else Color(0xFF6A4B32)
    val chain = height * 0.34f
    val links = 4
    repeat(links) { i ->
        drawCircle(
            brass, chain / links * 0.42f, top + Offset(0f, chain / links * (i + 0.5f)), style = Stroke(height * 0.018f)
        )
    }
    val y = top.y + chain
    val body = height * 0.52f
    val w = body * 0.52f
    if (on) {
        val middle = Offset(top.x, y + body / 2)
        drawCircle(Brush.radialGradient(listOf(LampGold.copy(alpha = 0.35f), Color.Transparent), middle, body), body, middle)
    }
    drawCircle(shade, height * 0.055f, Offset(top.x, y + body + height * 0.035f))
    drawPath(Path().apply {
        moveTo(top.x, y)
        cubicTo(top.x + w * 0.75f, y, top.x + w * 0.62f, y + body * 0.55f, top.x + w, y + body * 0.92f)
        lineTo(top.x + w, y + body)
        lineTo(top.x - w, y + body)
        lineTo(top.x - w, y + body * 0.92f)
        cubicTo(top.x - w * 0.62f, y + body * 0.55f, top.x - w * 0.75f, y, top.x, y)
        close()
    }, Brush.horizontalGradient(listOf(shade, brass, shade), top.x - w, top.x + w))
    drawLine(shade, Offset(top.x - w * 0.72f, y + body * 0.76f), Offset(top.x + w * 0.72f, y + body * 0.76f), height * 0.018f)
}

/** An incense stick that burns from the right end to the left. [burnt] is 0 for a new one and 1 when it is gone. */
fun DrawScope.udbatti(burnt: Float, smoking: Boolean) {
    val y = size.height * 0.78f
    val thick = 4.dp.toPx()
    val end = size.width - thick
    val tip = thick + (end - thick) * (1 - burnt)
    drawLine(DarkBrown.copy(alpha = 0.22f), Offset(tip, y), Offset(end, y), thick, StrokeCap.Round) // the ash
    drawLine(Color(0xFF7A4A22), Offset(thick, y), Offset(tip, y), thick, StrokeCap.Round)
    drawCircle(MarigoldDeep, thick, Offset(tip, y))
    if (!smoking) return
    drawCircle(LampFlame, thick * 0.5f, Offset(tip, y))
    val curl = size.height * 0.2f
    drawPath(Path().apply {
        moveTo(tip, y - thick * 1.6f)
        cubicTo(tip - curl, y - curl * 1.4f, tip + curl, y - curl * 2.2f, tip, y - curl * 3.6f)
    }, DarkBrown.copy(alpha = 0.45f), style = Stroke(1.5.dp.toPx(), cap = StrokeCap.Round))
}

/** The faint rays and dome that stand behind the drawing at the top of a temple page. */
fun DrawScope.sanctumRays(center: Offset) {
    val reach = size.maxDimension
    repeat(24) { i ->
        val a = 2 * PI.toFloat() * i / 24
        val b = a + PI.toFloat() / 24
        drawPath(Path().apply {
            moveTo(center.x, center.y)
            lineTo(center.x + cos(a) * reach, center.y + sin(a) * reach)
            lineTo(center.x + cos(b) * reach, center.y + sin(b) * reach)
            close()
        }, LampGold.copy(alpha = 0.045f))
    }
}
