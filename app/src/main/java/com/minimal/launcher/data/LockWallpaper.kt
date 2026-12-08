package com.minimal.launcher.data

import android.app.WallpaperManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import com.minimal.launcher.domain.LockWallpaperSettings
import com.minimal.launcher.domain.toShortText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object LockWallpaperRenderer {

    fun render(width: Int, height: Int, settings: LockWallpaperSettings, quote: String?, screenTime: String?): Bitmap {
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val foreground = if (settings.darkBackground) Color.WHITE else Color.BLACK
        canvas.drawColor(if (settings.darkBackground) Color.BLACK else Color.WHITE)

        val margin = width * MARGIN_RATIO
        val textWidth = (width - 2 * margin).toInt()
        var top = height * TEXT_TOP_RATIO

        if (settings.intention.isNotBlank()) {
            val layout = layout(settings.intention.trim(), width * INTENTION_SIZE_RATIO, foreground, textWidth)
            drawAt(canvas, layout, margin, top)
            top += layout.height + width * GAP_RATIO
        }
        quote?.let {
            val layout = layout(it, width * QUOTE_SIZE_RATIO, foreground, textWidth)
            drawAt(canvas, layout, margin, top)
            top += layout.height + width * GAP_RATIO
        }
        screenTime?.let {
            val faded = Color.argb(FADED_ALPHA, Color.red(foreground), Color.green(foreground), Color.blue(foreground))
            drawAt(canvas, layout(it, width * CAPTION_SIZE_RATIO, faded, textWidth), margin, top)
        }
        return bitmap
    }

    private fun layout(text: String, sizePx: Float, color: Int, width: Int): StaticLayout {
        val paint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = sizePx
            this.color = color
            typeface = Typeface.create("sans-serif-light", Typeface.NORMAL)
        }
        return StaticLayout.Builder.obtain(text, 0, text.length, paint, width)
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .build()
    }

    private fun drawAt(canvas: Canvas, layout: StaticLayout, left: Float, top: Float) {
        canvas.save()
        canvas.translate(left, top)
        layout.draw(canvas)
        canvas.restore()
    }

    private const val MARGIN_RATIO = 0.12f
    private const val TEXT_TOP_RATIO = 0.55f
    private const val INTENTION_SIZE_RATIO = 0.065f
    private const val QUOTE_SIZE_RATIO = 0.05f
    private const val CAPTION_SIZE_RATIO = 0.04f
    private const val GAP_RATIO = 0.05f
    private const val FADED_ALPHA = 150
}

class LockWallpaperApplier(
    private val context: Context,
    private val usageRepository: UsageRepository,
) {
    private val prefs = context.getSharedPreferences("lock_wallpaper", Context.MODE_PRIVATE)

    suspend fun apply(settings: LockWallpaperSettings): Boolean = withContext(Dispatchers.Default) {
        val quote = settings.pickQuote(prefs.getString(LAST_QUOTE_KEY, null))
        val metrics = context.resources.displayMetrics
        val screenTime = usageRepository.totalToday()
            .takeIf { settings.showScreenTime && usageRepository.hasAccess() }
            ?.let { "${it.toShortText()} today" }
        val bitmap = LockWallpaperRenderer.render(metrics.widthPixels, metrics.heightPixels, settings, quote, screenTime)
        runCatching {
            WallpaperManager.getInstance(context).setBitmap(bitmap, null, true, WallpaperManager.FLAG_LOCK)
        }.onSuccess { prefs.edit().putString(LAST_QUOTE_KEY, quote).apply() }.isSuccess
    }

    private companion object {
        const val LAST_QUOTE_KEY = "last_quote"
    }
}
