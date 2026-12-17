package com.example.data.music

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream

/**
 * Generates a high-resolution 1080x1350 Naxora Wrapped PNG card in cache/shared_media/
 * and launches a native Android share sheet via FileProvider.
 */
object WrappedCardExporter {

    fun shareWrappedCard(context: Context, summary: WrappedSummary): Result<Unit> {
        return try {
            val bitmap = renderWrappedBitmap(summary)
            val sharedDir = File(context.cacheDir, "shared_media").apply {
                if (!exists()) mkdirs()
            }
            val outFile = File(sharedDir, "naxora_wrapped_card.png")
            FileOutputStream(outFile).use { stream ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 96, stream)
            }
            bitmap.recycle()

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                outFile
            )

            val shareText = buildString {
                append("My Naxora Wrapped: ${summary.personaTitle}! ")
                append("${summary.totalMinutes} mins • Top Mood: ${summary.topMood.label}")
                summary.topArtists.firstOrNull()?.let { append(" • #1 Artist: ${it.first}") }
            }

            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_TEXT, shareText)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(sendIntent, "Share My Naxora Wrapped").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun renderWrappedBitmap(summary: WrappedSummary): Bitmap {
        val width = 1080
        val height = 1350
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val accentInt = summary.accentHex.toInt()
        val bgPaint = Paint().apply {
            shader = LinearGradient(
                0f, 0f, width.toFloat(), height.toFloat(),
                intArrayOf(0xFF050814.toInt(), 0xFF0C152B.toInt(), 0xFF071B1E.toInt()),
                floatArrayOf(0f, 0.55f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        // Subtle aura glow circle
        val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accentInt
            alpha = 45
        }
        canvas.drawCircle(width * 0.8f, height * 0.2f, 320f, glowPaint)
        canvas.drawCircle(width * 0.2f, height * 0.82f, 260f, glowPaint)

        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 4f
            color = accentInt
            alpha = 180
        }
        canvas.drawRoundRect(RectF(42f, 42f, width - 42f, height - 42f), 44f, 44f, borderPaint)

        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accentInt
            textSize = 34f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            letterSpacing = 0.08f
        }
        canvas.drawText("NAXORA WRAPPED", 86f, 130f, labelPaint)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 68f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText(summary.personaTitle.take(26), 86f, 224f, titlePaint)

        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFA8B3CE.toInt()
            textSize = 32f
        }
        canvas.drawText(summary.personaTagline.take(46), 86f, 282f, subPaint)

        // Stat pill cards
        val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF121C33.toInt()
        }
        canvas.drawRoundRect(RectF(86f, 340f, 520f, 520f), 28f, 28f, cardPaint)
        canvas.drawRoundRect(RectF(560f, 340f, 994f, 520f), 28f, 28f, cardPaint)

        val bigStatPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accentInt
            textSize = 72f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val statCapPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFA8B3CE.toInt()
            textSize = 28f
        }
        canvas.drawText("${summary.totalMinutes}", 120f, 440f, bigStatPaint)
        canvas.drawText("Minutes Played", 120f, 488f, statCapPaint)

        canvas.drawText("${summary.avgBpm}", 594f, 440f, bigStatPaint)
        canvas.drawText("Sweet Spot BPM", 594f, 488f, statCapPaint)

        // Top Artists section
        val sectionPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accentInt
            textSize = 30f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val rowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 38f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }

        canvas.drawText("TOP ARTISTS", 86f, 610f, sectionPaint)
        summary.topArtists.take(4).forEachIndexed { idx, (artist, _) ->
            canvas.drawText("${idx + 1}.  ${artist.take(28)}", 86f, 672f + idx * 58f, rowPaint)
        }

        // Top Tracks section
        canvas.drawText("TOP SONGS", 86f, 955f, sectionPaint)
        summary.topTracks.take(4).forEachIndexed { idx, (track, _) ->
            canvas.drawText("${idx + 1}.  ${track.title.take(26)}", 86f, 1018f + idx * 58f, rowPaint)
        }

        // Footer aura badge
        canvas.drawText("Top Mood: ${summary.topMood.label}", 86f, 1268f, statCapPaint)
        return bitmap
    }
}
