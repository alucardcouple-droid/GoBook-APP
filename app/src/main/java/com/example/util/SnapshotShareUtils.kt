package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

suspend fun shareBitmapAsPng(
    context: Context,
    bitmap: Bitmap,
    fileNamePrefix: String = "gobook-snapshot"
): Result<Unit> = runCatching {
    val file = withContext(Dispatchers.IO) {
        val dir = File(context.cacheDir, "snapshots").apply { mkdirs() }
        // Clean stale snapshots so cache stays minimal
        dir.listFiles()?.forEach { old ->
            if (old.isFile && System.currentTimeMillis() - old.lastModified() > 3_600_000L) {
                old.delete()
            }
        }
        val target = File(dir, "$fileNamePrefix-${getTodayIso()}.png")
        FileOutputStream(target).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        target
    }

    val uri = FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        file
    )

    val shareIntent = Intent(Intent.ACTION_SEND).apply {
        type = "image/png"
        putExtra(Intent.EXTRA_STREAM, uri)
        putExtra(Intent.EXTRA_SUBJECT, "GoBook Monthly Summary")
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }

    val chooser = Intent.createChooser(shareIntent, "Share GoBook Snapshot").apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    context.startActivity(chooser)
}
