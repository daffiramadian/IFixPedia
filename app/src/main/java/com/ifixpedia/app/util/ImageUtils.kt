
package com.ifixpedia.app.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import java.io.ByteArrayOutputStream
import androidx.core.graphics.scale

object ImageUtils {

    fun uriToJpegBytes(
        context: Context,
        uri: Uri,
        maxSize: Int,
        quality: Int
    ): ByteArray {
        require(maxSize > 0) { "maxSize harus lebih dari 0" }
        require(quality in 0..100) { "quality harus 0–100" }

        val input = context.contentResolver.openInputStream(uri)
            ?: error("Gagal membuka gambar")

        val bitmap = input.use {
            BitmapFactory.decodeStream(it)
        } ?: error("File bukan gambar yang valid")

        val ratio = minOf(
            1f,
            maxSize.toFloat() / maxOf(bitmap.width, bitmap.height)
        )

        val resized = if (ratio < 1f) {
            bitmap.scale(
                (bitmap.width * ratio).toInt().coerceAtLeast(1),
                (bitmap.height * ratio).toInt().coerceAtLeast(1),
                filter = true
            )
        } else {
            bitmap
        }

        return try {
            ByteArrayOutputStream().use { output ->
                check(
                    resized.compress(
                        Bitmap.CompressFormat.JPEG,
                        quality,
                        output
                    )
                ) { "Gagal mengubah gambar menjadi JPEG" }

                output.toByteArray()
            }
        } finally {
            if (resized !== bitmap) resized.recycle()
            bitmap.recycle()
        }
    }
}
