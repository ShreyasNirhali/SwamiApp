package com.example.utils

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.compose.ui.graphics.toArgb
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.data.DailyThought
import com.example.ui.theme.DeepSaffron
import com.example.ui.theme.PothiEdge
import com.example.ui.theme.PothiInk
import com.example.ui.theme.PothiPaper
import com.example.ui.theme.PothiRed
import java.io.File

/** Sends the thought of the day as a picture of a pothi page, with the words and the app's link as text. */
object ShareThought {
    private const val WIDTH = 1080
    private const val HEIGHT = 1350

    fun intent(context: Context, thought: DailyThought): Intent {
        val folder = File(context.cacheDir, "shared").apply { mkdirs() }
        val file = File(folder, "aajcha-vichar.png")
        file.outputStream().use { picture(context, thought).compress(Bitmap.CompressFormat.PNG, 100, it) }
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.files", file)
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(
                Intent.EXTRA_TEXT,
                thought.lines.joinToString("\n") + "\n(${thought.source})\n\n॥ श्री स्वामी समर्थ ॥\n" +
                    "https://play.google.com/store/apps/details?id=${context.packageName}"
            )
            clipData = ClipData.newRawUri(null, uri) // lets the share sheet show the picture
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        return Intent.createChooser(send, null)
    }

    fun picture(context: Context, thought: DailyThought): Bitmap {
        val bitmap = Bitmap.createBitmap(WIDTH, HEIGHT, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val w = WIDTH.toFloat()
        val h = HEIGHT.toFloat()
        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)

        paint.shader = LinearGradient(
            0f, 0f, w, 0f,
            intArrayOf(PothiEdge.toArgb(), PothiPaper.toArgb(), PothiPaper.toArgb(), PothiEdge.toArgb()),
            floatArrayOf(0f, 0.2f, 0.8f, 1f), Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, w, h, paint)
        paint.shader = null

        paint.color = DeepSaffron.toArgb()
        canvas.drawRect(0f, 0f, w, 22f, paint)
        canvas.drawRect(0f, h - 22f, w, h, paint)
        paint.color = PothiRed.toArgb()
        paint.strokeWidth = 4f
        listOf(56f, 70f, w - 70f, w - 56f).forEach { canvas.drawLine(it, 22f, it, h - 22f, paint) }

        val swami = BitmapFactory.decodeResource(context.resources, R.drawable.swami_icon)
        canvas.drawBitmap(swami, null, RectF(w / 2 - 190, 80f, w / 2 + 190, 460f), paint)

        val font = ResourcesCompat.getFont(context, R.font.tiro_devanagari_marathi)
        fun text(words: String, size: Float, color: Int, top: Float): Float {
            val layout = StaticLayout.Builder.obtain(
                words, 0, words.length,
                TextPaint(Paint.ANTI_ALIAS_FLAG).apply { typeface = font; textSize = size; this.color = color },
                WIDTH - 200
            ).setAlignment(Layout.Alignment.ALIGN_CENTER).setLineSpacing(0f, 1.15f).build()
            canvas.save()
            canvas.translate(100f, top)
            layout.draw(canvas)
            canvas.restore()
            return top + layout.height
        }
        var y = text("॥ आजचा विचार ॥", 50f, PothiRed.toArgb(), 500f)
        y = text(thought.lines.joinToString("\n"), 78f, PothiInk.toArgb(), y + 50f)
        text(thought.source, 40f, PothiInk.toArgb(), y + 40f)
        return bitmap
    }
}
