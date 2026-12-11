package com.example.util

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ImageDecoder
import android.graphics.Rect
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

data class CompressedMediaResult(
    val compressedBytes: ByteArray,
    val originalBytes: Long,
    val width: Int,
    val height: Int,
    val jpegQuality: Int,
    val isPdf: Boolean = false
) {
    val compressedKb: Int get() = max(1, (compressedBytes.size + 512) / 1024)
    val originalKb: Int get() = if (originalBytes <= 0L) 0 else max(1, ((originalBytes + 512L) / 1024L).toInt())
}

object DeviceImageCompressor {

    suspend fun compressImageToTargetKb(
        context: Context,
        sourceUri: Uri,
        targetKb: Int,
        maxDimensionPx: Int = 1400
    ): CompressedMediaResult = withContext(Dispatchers.IO) {
        val originalSize = queryFileSize(context, sourceUri)
        val decoded = decodeScaledBitmap(context, sourceUri, maxDimensionPx)
            ?: throw IllegalStateException("Could not read selected image.")

        var workingBitmap = decoded
        var bestBytes = compressBitmapAtQuality(workingBitmap, 90)
        var bestQuality = 90
        val targetBytes = max(5, targetKb) * 1024

        // First try binary search on JPEG quality at current resolution
        if (bestBytes.size > targetBytes) {
            var low = 18
            var high = 92
            var foundUnderTarget = false
            while (low <= high) {
                val mid = (low + high) / 2
                val attempt = compressBitmapAtQuality(workingBitmap, mid)
                if (attempt.size <= targetBytes) {
                    bestBytes = attempt
                    bestQuality = mid
                    foundUnderTarget = true
                    low = mid + 1
                } else {
                    high = mid - 1
                }
            }

            // If even low JPEG quality is above target KB, gently scale down dimensions until it fits
            var step = 0
            while (!foundUnderTarget && step < 6 && workingBitmap.width > 180 && workingBitmap.height > 180) {
                val nextW = max(160, (workingBitmap.width * 0.78f).roundToInt())
                val nextH = max(160, (workingBitmap.height * 0.78f).roundToInt())
                val scaled = Bitmap.createScaledBitmap(workingBitmap, nextW, nextH, true)
                if (workingBitmap != decoded) {
                    workingBitmap.recycle()
                }
                workingBitmap = scaled

                var qLow = 20
                var qHigh = 86
                while (qLow <= qHigh) {
                    val mid = (qLow + qHigh) / 2
                    val attempt = compressBitmapAtQuality(workingBitmap, mid)
                    if (attempt.size <= targetBytes) {
                        bestBytes = attempt
                        bestQuality = mid
                        foundUnderTarget = true
                        qLow = mid + 1
                    } else {
                        qHigh = mid - 1
                    }
                }
                if (!foundUnderTarget) {
                    bestBytes = compressBitmapAtQuality(workingBitmap, 22)
                    bestQuality = 22
                }
                step++
            }
        }

        val outWidth = workingBitmap.width
        val outHeight = workingBitmap.height
        if (workingBitmap != decoded) {
            workingBitmap.recycle()
        }
        decoded.recycle()

        CompressedMediaResult(
            compressedBytes = bestBytes,
            originalBytes = originalSize,
            width = outWidth,
            height = outHeight,
            jpegQuality = bestQuality,
            isPdf = false
        )
    }

    suspend fun createPdfFromImageUri(
        context: Context,
        sourceUri: Uri,
        targetKb: Int
    ): CompressedMediaResult = withContext(Dispatchers.IO) {
        // Compress the image inside the target budget (leave ~12 KB room for PDF wrapper)
        val imageGoalKb = max(12, targetKb - 12)
        val compressedImg = compressImageToTargetKb(
            context = context,
            sourceUri = sourceUri,
            targetKb = imageGoalKb,
            maxDimensionPx = 1240
        )

        val pageBitmap = BitmapFactory.decodeByteArray(
            compressedImg.compressedBytes,
            0,
            compressedImg.compressedBytes.size
        ) ?: throw IllegalStateException("Unable to encode image into PDF.")

        val pdf = PdfDocument()
        // Standard A4-like proportion around 1240px max side
        val pageWidth = max(595, pageBitmap.width)
        val pageHeight = max(842, pageBitmap.height)
        val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()
        val page = pdf.startPage(pageInfo)
        val canvas: Canvas = page.canvas
        canvas.drawColor(Color.WHITE)

        val scale = min(
            (pageWidth - 32f) / pageBitmap.width.toFloat(),
            (pageHeight - 32f) / pageBitmap.height.toFloat()
        )
        val drawW = (pageBitmap.width * scale).roundToInt()
        val drawH = (pageBitmap.height * scale).roundToInt()
        val left = (pageWidth - drawW) / 2
        val top = (pageHeight - drawH) / 2
        canvas.drawBitmap(
            pageBitmap,
            null,
            Rect(left, top, left + drawW, top + drawH),
            null
        )
        pdf.finishPage(page)
        pageBitmap.recycle()

        val pdfStream = ByteArrayOutputStream()
        pdf.writeTo(pdfStream)
        pdf.close()

        CompressedMediaResult(
            compressedBytes = pdfStream.toByteArray(),
            originalBytes = compressedImg.originalBytes,
            width = pageWidth,
            height = pageHeight,
            jpegQuality = compressedImg.jpegQuality,
            isPdf = true
        )
    }

    /**
     * Zero-permission MediaStore export on Android 10+ (API 29+).
     * Returns null on Android 7-9 so the UI can trigger zero-permission SAF CreateDocument instead.
     */
    suspend fun saveToDeviceMediaStoreIfSupported(
        context: Context,
        bytes: ByteArray,
        fileName: String,
        isPdf: Boolean
    ): Uri? = withContext(Dispatchers.IO) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return@withContext null

        val resolver = context.contentResolver
        val collection = if (isPdf) {
            MediaStore.Downloads.EXTERNAL_CONTENT_URI
        } else {
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI
        }
        val relativePath = if (isPdf) {
            "${Environment.DIRECTORY_DOWNLOADS}/WebNexus"
        } else {
            "${Environment.DIRECTORY_PICTURES}/WebNexus"
        }

        val values = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
            put(MediaStore.MediaColumns.MIME_TYPE, if (isPdf) "application/pdf" else "image/jpeg")
            put(MediaStore.MediaColumns.RELATIVE_PATH, relativePath)
            put(MediaStore.MediaColumns.IS_PENDING, 1)
        }

        val uri = resolver.insert(collection, values) ?: return@withContext null
        try {
            resolver.openOutputStream(uri)?.use { out ->
                out.write(bytes)
                out.flush()
            } ?: throw IllegalStateException("Cannot write output file.")
            values.clear()
            values.put(MediaStore.MediaColumns.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
            uri
        } catch (e: Exception) {
            resolver.delete(uri, null, null)
            throw e
        }
    }

    suspend fun writeBytesToUri(context: Context, targetUri: Uri, bytes: ByteArray) =
        withContext(Dispatchers.IO) {
            context.contentResolver.openOutputStream(targetUri)?.use { out ->
                out.write(bytes)
                out.flush()
            } ?: throw IllegalStateException("Unable to save file to selected location.")
        }

    private fun compressBitmapAtQuality(bitmap: Bitmap, quality: Int): ByteArray {
        val out = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, quality.coerceIn(10, 100), out)
        return out.toByteArray()
    }

    private fun decodeScaledBitmap(context: Context, uri: Uri, maxDim: Int): Bitmap? {
        val resolver = context.contentResolver
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            return runCatching {
                val source = ImageDecoder.createSource(resolver, uri)
                ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                    decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                    val w = info.size.width
                    val h = info.size.height
                    if (w > maxDim || h > maxDim) {
                        val scale = min(maxDim.toFloat() / w, maxDim.toFloat() / h)
                        decoder.setTargetSize(
                            max(1, (w * scale).roundToInt()),
                            max(1, (h * scale).roundToInt())
                        )
                    }
                }
            }.getOrNull()
        }

        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        var sample = 1
        while (bounds.outWidth / sample > maxDim || bounds.outHeight / sample > maxDim) {
            sample *= 2
        }
        val opts = BitmapFactory.Options().apply { inSampleSize = sample }
        return resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) }
    }

    private fun queryFileSize(context: Context, uri: Uri): Long {
        return runCatching {
            context.contentResolver.openAssetFileDescriptor(uri, "r")?.use { afd ->
                afd.length.takeIf { it > 0L } ?: 0L
            } ?: 0L
        }.getOrDefault(0L)
    }
}
