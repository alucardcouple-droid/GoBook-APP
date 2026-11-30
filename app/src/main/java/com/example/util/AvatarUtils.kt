package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.util.Base64
import android.util.LruCache
import androidx.compose.ui.graphics.Color
import com.example.model.CategoryIconId
import java.io.ByteArrayOutputStream
import kotlin.math.min

data class AvatarPresetOption(
    val id: String,
    val label: String,
    val startColor: Color,
    val endColor: Color,
    val icon: CategoryIconId
)

val PERSONAL_AVATAR_PRESETS = listOf(
    AvatarPresetOption("preset:p-emerald", "Mint", Color(0xFF34D399), Color(0xFF14B8A6), CategoryIconId.SPARKLES),
    AvatarPresetOption("preset:p-sky", "Sky", Color(0xFF38BDF8), Color(0xFF6366F1), CategoryIconId.SPARKLES),
    AvatarPresetOption("preset:p-violet", "Violet", Color(0xFFA78BFA), Color(0xFFD946EF), CategoryIconId.GRAD),
    AvatarPresetOption("preset:p-amber", "Amber", Color(0xFFFBBF24), Color(0xFFF97316), CategoryIconId.GIFT),
    AvatarPresetOption("preset:p-rose", "Rose", Color(0xFFFB7185), Color(0xFFEC4899), CategoryIconId.HEART)
)

val FAMILY_AVATAR_PRESETS = listOf(
    AvatarPresetOption("preset:f-home", "Home", Color(0xFF34D399), Color(0xFF06B6D4), CategoryIconId.HOME),
    AvatarPresetOption("preset:f-users", "Family", Color(0xFF38BDF8), Color(0xFF2563EB), CategoryIconId.HEART),
    AvatarPresetOption("preset:f-heart", "Love", Color(0xFFFB7185), Color(0xFFEC4899), CategoryIconId.HEART),
    AvatarPresetOption("preset:f-piggy", "Vault", Color(0xFFFBBF24), Color(0xFFF97316), CategoryIconId.PIGGY),
    AvatarPresetOption("preset:f-sparkles", "Dream", Color(0xFFA78BFA), Color(0xFF6366F1), CategoryIconId.SPARKLES)
)

val ALL_AVATAR_PRESETS = PERSONAL_AVATAR_PRESETS + FAMILY_AVATAR_PRESETS

private val AVATAR_REGEX =
    Regex("^(preset:[a-z0-9_\\-]{1,24}|data:image/(jpeg|png|webp);base64,[A-Za-z0-9+/=]+)$")

fun isValidAvatarValue(value: String?): Boolean =
    value != null && value.length in 1..45000 && AVATAR_REGEX.matches(value)

fun findAvatarPreset(value: String?): AvatarPresetOption? =
    ALL_AVATAR_PRESETS.firstOrNull { it.id == value }

fun compressUriToAvatarDataUrl(context: Context, uri: Uri): Result<String> = runCatching {
    val decoded = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        val source = ImageDecoder.createSource(context.contentResolver, uri)
        ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            val maxDim = maxOf(info.size.width, info.size.height)
            if (maxDim > 512) {
                val scale = 512f / maxDim.toFloat()
                decoder.setTargetSize(
                    (info.size.width * scale).toInt().coerceAtLeast(1),
                    (info.size.height * scale).toInt().coerceAtLeast(1)
                )
            }
        }
    } else {
        context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream)
        } ?: error("Could not read selected image.")
    }

    val squareSize = min(decoded.width, decoded.height).coerceAtLeast(1)
    val startX = (decoded.width - squareSize) / 2
    val startY = (decoded.height - squareSize) / 2
    val cropped = Bitmap.createBitmap(decoded, startX, startY, squareSize, squareSize)

    val sizes = listOf(144, 112, 88)
    val qualities = listOf(82, 68, 52)
    for (targetSize in sizes) {
        val scaled = Bitmap.createScaledBitmap(cropped, targetSize, targetSize, true)
        for (quality in qualities) {
            val out = ByteArrayOutputStream()
            scaled.compress(Bitmap.CompressFormat.JPEG, quality, out)
            val b64 = Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
            val dataUrl = "data:image/jpeg;base64,$b64"
            if (dataUrl.length <= 44_000 && isValidAvatarValue(dataUrl)) {
                return@runCatching dataUrl
            }
        }
    }
    error("Selected photo is too large even after compression.")
}

private val TRANSACTION_IMAGE_REGEX =
    Regex("^data:image/(jpeg|png|webp);base64,[A-Za-z0-9+/=]+$")

fun isValidTransactionImageValue(value: String?): Boolean =
    value != null && value.length in 1..45000 && TRANSACTION_IMAGE_REGEX.matches(value)

fun compressUriToTransactionImageDataUrl(context: Context, uri: Uri): Result<String> = runCatching {
    val decoded = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        val source = ImageDecoder.createSource(context.contentResolver, uri)
        ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            val maxDim = maxOf(info.size.width, info.size.height)
            if (maxDim > 720) {
                val scale = 720f / maxDim.toFloat()
                decoder.setTargetSize(
                    (info.size.width * scale).toInt().coerceAtLeast(1),
                    (info.size.height * scale).toInt().coerceAtLeast(1)
                )
            }
        }
    } else {
        context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream)
        } ?: error("Could not read selected image.")
    }

    val srcW = decoded.width.coerceAtLeast(1)
    val srcH = decoded.height.coerceAtLeast(1)
    val maxEdges = listOf(480, 384, 300, 240)
    val qualities = listOf(80, 68, 54, 42)
    for (edge in maxEdges) {
        val scale = if (maxOf(srcW, srcH) > edge) edge.toFloat() / maxOf(srcW, srcH).toFloat() else 1f
        val targetW = (srcW * scale).toInt().coerceAtLeast(1)
        val targetH = (srcH * scale).toInt().coerceAtLeast(1)
        val scaled = if (targetW != srcW || targetH != srcH) {
            Bitmap.createScaledBitmap(decoded, targetW, targetH, true)
        } else {
            decoded
        }
        for (quality in qualities) {
            val out = ByteArrayOutputStream()
            scaled.compress(Bitmap.CompressFormat.JPEG, quality, out)
            val b64 = Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
            val dataUrl = "data:image/jpeg;base64,$b64"
            if (dataUrl.length <= 42_000 && isValidTransactionImageValue(dataUrl)) {
                return@runCatching dataUrl
            }
        }
    }
    error("Selected photo is too large even after compression.")
}

private val decodedBitmapCache = object : LruCache<String, Bitmap>(6 * 1024 * 1024) {
    override fun sizeOf(key: String, value: Bitmap): Int = value.allocationByteCount.coerceAtLeast(1)
}

fun decodeAvatarBitmap(dataUrl: String): Bitmap? {
    if (!dataUrl.startsWith("data:image/")) return null
    val cacheKey = "${dataUrl.length}:${dataUrl.hashCode()}"
    decodedBitmapCache.get(cacheKey)?.let { cached ->
        if (!cached.isRecycled) return cached
    }
    val commaIdx = dataUrl.indexOf(',')
    if (commaIdx < 0) return null
    return runCatching {
        val bytes = Base64.decode(dataUrl.substring(commaIdx + 1), Base64.DEFAULT)
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.also { bmp ->
            decodedBitmapCache.put(cacheKey, bmp)
        }
    }.getOrNull()
}
