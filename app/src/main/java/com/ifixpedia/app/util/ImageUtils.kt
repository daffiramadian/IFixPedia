package com.ifixpedia.app.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream

object ImageUtils {

    /**
     * Membaca gambar dari Uri, mengecilkannya (sisi terpanjang = maxSize piksel),
     * lalu mengubahnya jadi teks Base64 (JPEG).
     *
     * Foto profil : maxSize = 256,  quality = 70  (sekitar 10-30 KB)
     * Foto KTP    : maxSize = 1280, quality = 78  (sekitar 150-250 KB)
     */
    suspend fun uriToBase64(
        context: Context,
        uri: Uri,
        maxSize: Int = 256,
        quality: Int = 70
    ): String = withContext(Dispatchers.IO) {
        val bitmap = decode(context, uri, maxSize)
        val out = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, quality, out)
        Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
    }

    fun base64ToBitmap(base64: String): Bitmap? = runCatching {
        val bytes = Base64.decode(base64, Base64.DEFAULT)
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
    }.getOrNull()

    private fun decode(context: Context, uri: Uri, maxSize: Int): Bitmap {
        val resolver = context.contentResolver

        // Android 9+ : ImageDecoder otomatis memutar gambar sesuai orientasi foto
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val source = ImageDecoder.createSource(resolver, uri)
            return ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                val w = info.size.width
                val h = info.size.height
                val scale = minOf(1f, maxSize.toFloat() / maxOf(w, h))
                decoder.setTargetSize(
                    (w * scale).toInt().coerceAtLeast(1),
                    (h * scale).toInt().coerceAtLeast(1)
                )
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            }
        }

        // Android 8 ke bawah : versi sederhana (orientasi EXIF tidak diperbaiki)
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        var sample = 1
        while (maxOf(bounds.outWidth, bounds.outHeight) / sample > maxSize * 2) sample *= 2

        val options = BitmapFactory.Options().apply { inSampleSize = sample }
        val raw = resolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, options)
        } ?: error("Gagal membaca gambar")

        val scale = minOf(1f, maxSize.toFloat() / maxOf(raw.width, raw.height))
        return Bitmap.createScaledBitmap(
            raw,
            (raw.width * scale).toInt().coerceAtLeast(1),
            (raw.height * scale).toInt().coerceAtLeast(1),
            true
        )
    }
}
