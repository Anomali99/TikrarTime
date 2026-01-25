package id.my.anomali99.tikrartime.util

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import android.graphics.Typeface
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream

object ShareUtils {

    fun shareAchievementImage(context: Context, points: Int, streak: Int, isLegendary: Boolean) {
        val width = 1080
        val height = 1080
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val colorTop = if (isLegendary) Color.parseColor("#1A237E") else Color.parseColor("#004D40")
        val colorBottom = if (isLegendary) Color.BLACK else Color.parseColor("#00897B")

        val shader = LinearGradient(
            0f, 0f, 0f, height.toFloat(),
            colorTop,
            colorBottom,
            Shader.TileMode.CLAMP
        )
        val bgPaint = Paint().apply {
            this.shader = shader
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        val decorPaint = Paint().apply {
            color = Color.WHITE
            style = Paint.Style.FILL
            alpha = 20
            isAntiAlias = true
        }
        canvas.drawCircle(width.toFloat(), 0f, 500f, decorPaint)
        canvas.drawCircle(0f, height.toFloat(), 400f, decorPaint)

        decorPaint.style = Paint.Style.STROKE
        decorPaint.strokeWidth = 4f
        decorPaint.alpha = 40
        canvas.drawCircle(width / 2f, height / 2f + 80f, 350f, decorPaint)

        val textPaint = Paint().apply {
            color = Color.WHITE
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
        }
        val goldPaint = Paint().apply {
            color = Color.parseColor("#FFD700")
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
            setShadowLayer(12f, 0f, 0f, Color.parseColor("#AA000000"))
        }

        textPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        textPaint.textSize = 90f
        textPaint.setShadowLayer(5f, 0f, 0f, Color.DKGRAY)

        val titleY = 180f
        canvas.drawText("TikrarTime", width / 2f, titleY, textPaint)
        textPaint.clearShadowLayer()

        textPaint.typeface = Typeface.DEFAULT
        textPaint.textSize = 40f
        textPaint.alpha = 220
        canvas.drawText(
            "Perjalanan Menjaga Hafalan",
            width / 2f, titleY + 60f, textPaint
        )

        goldPaint.textSize = 280f
        goldPaint.typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        val yCenter = height / 2f + 60f
        canvas.drawText("$points", width / 2f, yCenter, goldPaint)

        textPaint.textSize = 50f
        textPaint.typeface = Typeface.DEFAULT
        textPaint.alpha = 255
        canvas.drawText("Total XP Terkumpul", width / 2f, yCenter + 90f, textPaint)

        val linePaint = Paint().apply {
            color = Color.WHITE
            alpha = 80
            strokeWidth = 3f
        }
        canvas.drawLine(250f, yCenter + 160f, width - 250f, yCenter + 160f, linePaint)

        textPaint.textSize = 70f
        textPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("$streak Hari Streak 🔥", width / 2f, yCenter + 260f, textPaint)

        textPaint.textSize = 30f
        textPaint.typeface = Typeface.MONOSPACE
        textPaint.alpha = 180
        textPaint.textAlign = Paint.Align.CENTER

        canvas.drawText("Rilis Komunitas @ GitHub: Anomali99", width / 2f, height - 80f, textPaint)

        try {
            val cachePath = File(context.cacheDir, "images")
            cachePath.mkdirs()

            val stream = FileOutputStream("$cachePath/tikrar_share.png")
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
            stream.close()

            val newFile = File(cachePath, "tikrar_share.png")

            val contentUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                newFile
            )

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, contentUri)
                clipData = ClipData.newRawUri(null, contentUri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            val chooserIntent = Intent.createChooser(shareIntent, "Bagikan Statistik")
            chooserIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(chooserIntent)

        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}