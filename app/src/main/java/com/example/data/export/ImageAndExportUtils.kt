package com.example.data.export

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import androidx.core.content.FileProvider
import com.example.data.local.BinHistoryEntity
import com.example.data.local.ComplaintEntity
import com.example.data.local.SmartBinEntity
import com.example.data.local.UserEntity
import com.example.data.model.DashboardStats
import com.example.data.model.LocalityStats
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ImageUtils {
    /**
     * Compresses a picked/captured image into internal app storage, optionally center-square cropping (for avatars).
     */
    fun compressAndSaveUri(
        context: Context,
        sourceUri: Uri,
        fileNamePrefix: String,
        centerSquareCrop: Boolean = false,
        maxDimension: Int = 900,
        quality: Int = 78
    ): String? {
        return runCatching {
            val stream = context.contentResolver.openInputStream(sourceUri) ?: return null
            val original = stream.use { BitmapFactory.decodeStream(it) } ?: return null

            val processed = if (centerSquareCrop) {
                val side = minOf(original.width, original.height)
                val x = (original.width - side) / 2
                val y = (original.height - side) / 2
                val squared = Bitmap.createBitmap(original, x, y, side, side)
                val target = minOf(maxDimension, side)
                Bitmap.createScaledBitmap(squared, target, target, true)
            } else {
                val scale = minOf(1f, maxDimension.toFloat() / maxOf(original.width, original.height))
                if (scale < 1f) {
                    Bitmap.createScaledBitmap(
                        original,
                        (original.width * scale).toInt().coerceAtLeast(1),
                        (original.height * scale).toInt().coerceAtLeast(1),
                        true
                    )
                } else original
            }

            val dir = File(context.filesDir, "compressed_photos").apply { mkdirs() }
            val outFile = File(dir, "${fileNamePrefix}_${System.currentTimeMillis()}.jpg")
            FileOutputStream(outFile).use { fos ->
                processed.compress(Bitmap.CompressFormat.JPEG, quality, fos)
            }
            outFile.absolutePath
        }.getOrNull()
    }

    fun createCameraOutputUri(context: Context, prefix: String): Pair<Uri, File> {
        val dir = File(context.cacheDir, "camera_captures").apply { mkdirs() }
        val file = File(dir, "${prefix}_${System.currentTimeMillis()}.jpg")
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        return uri to file
    }

    /**
     * Deterministic visual QR-style matrix bitmap for demonstration smart dustbins.
     */
    fun generateQrBitmap(payload: String, sizePx: Int = 360): Bitmap {
        val gridSize = 21
        val matrix = Array(gridSize) { BooleanArray(gridSize) }

        fun drawFinder(top: Int, left: Int) {
            for (r in 0..6) {
                for (c in 0..6) {
                    val border = r == 0 || r == 6 || c == 0 || c == 6
                    val center = r in 2..4 && c in 2..4
                    matrix[top + r][left + c] = border || center
                }
            }
        }
        drawFinder(0, 0)
        drawFinder(0, gridSize - 7)
        drawFinder(gridSize - 7, 0)

        var hash = payload.hashCode().toLong() and 0xFFFFFFFFL
        for (r in 0 until gridSize) {
            for (c in 0 until gridSize) {
                val inTopLeft = r < 8 && c < 8
                val inTopRight = r < 8 && c >= gridSize - 8
                val inBottomLeft = r >= gridSize - 8 && c < 8
                if (!inTopLeft && !inTopRight && !inBottomLeft) {
                    hash = (hash * 1103515245L + 12345L + (r * 31 + c)) and 0x7FFFFFFFL
                    matrix[r][c] = (hash % 3L) != 0L
                }
            }
        }

        val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        canvas.drawColor(Color.WHITE)
        val paint = Paint().apply { color = Color.parseColor("#0F172A") }
        val pad = sizePx * 0.08f
        val cell = (sizePx - pad * 2) / gridSize
        for (r in 0 until gridSize) {
            for (c in 0 until gridSize) {
                if (matrix[r][c]) {
                    canvas.drawRect(
                        pad + c * cell,
                        pad + r * cell,
                        pad + (c + 1) * cell,
                        pad + (r + 1) * cell,
                        paint
                    )
                }
            }
        }
        return bmp
    }
}

object ExportUtils {
    private val dateFmt = SimpleDateFormat("dd MMM yyyy HH:mm", Locale.ENGLISH)

    fun buildComplaintsCsv(complaints: List<ComplaintEntity>): String {
        val sb = StringBuilder()
        sb.appendLine("ID,Title,Category,Severity,Status,Locality,Landmark,WaterPollution,SupportCount,IsDemo,CreatedAt")
        complaints.forEach { c ->
            fun esc(v: String) = "\"${v.replace("\"", "\"\"")}\""
            sb.appendLine(
                listOf(
                    esc(c.id),
                    esc(c.title),
                    esc(c.category),
                    esc(c.severity),
                    esc(c.status),
                    esc(c.locality),
                    esc(c.landmark),
                    c.isWaterPollution.toString(),
                    c.supportCount.toString(),
                    c.isDemo.toString(),
                    esc(dateFmt.format(Date(c.createdAtMillis)))
                ).joinToString(",")
            )
        }
        return sb.toString()
    }

    fun buildUserDataJson(
        user: UserEntity?,
        complaints: List<ComplaintEntity>,
        bins: List<SmartBinEntity>,
        localityStats: List<LocalityStats>
    ): String {
        val sb = StringBuilder()
        sb.appendLine("{")
        sb.appendLine("  \"app\": \"Navi Mumbai Smart Waste (Prototype)\",")
        sb.appendLine("  \"exportedAt\": \"${dateFmt.format(Date())}\",")
        sb.appendLine("  \"user\": { \"name\": \"${user?.name ?: "Guest"}\", \"role\": \"${user?.role ?: "CITIZEN"}\", \"locality\": \"${user?.homeLocality ?: "Vashi"}\", \"greenPoints\": ${user?.greenPoints ?: 0} },")
        sb.appendLine("  \"complaintsCount\": ${complaints.size},")
        sb.appendLine("  \"smartBinsCount\": ${bins.size},")
        sb.appendLine("  \"localitiesCount\": ${localityStats.size}")
        sb.appendLine("}")
        return sb.toString()
    }

    fun generateSustainabilityPdfFile(
        context: Context,
        stats: DashboardStats,
        localities: List<LocalityStats>,
        bins: List<SmartBinEntity>,
        binHistory: List<BinHistoryEntity>,
        complaints: List<ComplaintEntity>
    ): File {
        val doc = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = doc.startPage(pageInfo)
        val c = page.canvas

        val titlePaint = Paint().apply {
            color = Color.parseColor("#047857")
            textSize = 18f
            isFakeBoldText = true
        }
        val subPaint = Paint().apply {
            color = Color.parseColor("#334155")
            textSize = 10f
        }
        val headPaint = Paint().apply {
            color = Color.parseColor("#0F172A")
            textSize = 12f
            isFakeBoldText = true
        }
        val bodyPaint = Paint().apply {
            color = Color.parseColor("#1E293B")
            textSize = 9.5f
        }

        var y = 46f
        c.drawText("NAVI MUMBAI SMART WASTE — SUSTAINABILITY REPORT", 36f, y, titlePaint)
        y += 16f
        c.drawText("Independent Prototype by Ritesh Bhagat & Aaradhya Gupta • Not Connected to NMMC", 36f, y, subPaint)
        y += 14f
        c.drawText("Generated: ${dateFmt.format(Date())} • Demo Records: ${complaints.count { it.isDemo }} | User Records: ${complaints.count { !it.isDemo }}", 36f, y, subPaint)
        y += 24f

        c.drawText("1. Executive Summary (Shared Local Aggregation)", 36f, y, headPaint)
        y += 16f
        c.drawText("Total Complaints: ${stats.totalComplaints} | Pending: ${stats.pendingComplaints} | Verified: ${stats.verifiedComplaints} | Resolved: ${stats.resolvedComplaints}", 42f, y, bodyPaint)
        y += 14f
        c.drawText("Resolution Rate: ${stats.resolutionRatePercent}% | Active Hotspots: ${stats.activeHotspots} | Avg Resolution: ${String.format(Locale.ENGLISH, "%.1f", stats.avgResolutionHours)} hrs", 42f, y, bodyPaint)
        y += 14f
        c.drawText("Smart Bins Monitored (SIMULATED): ${bins.size} | Overflow Alerts: ${stats.overflowingBins} | Logged Collections: ${binHistory.size}", 42f, y, bodyPaint)
        y += 24f

        c.drawText("2. Locality Performance & Cleanliness Index (Indicative Prototype Scores)", 36f, y, headPaint)
        y += 16f
        localities.forEach { loc ->
            if (y < 760f) {
                c.drawText(
                    "${loc.locality.name.padEnd(15)} | Reports: ${loc.totalReports} | Open: ${loc.openComplaints} | Resolved: ${loc.resolvedComplaints} | Score: ${loc.cleanlinessScore}/100 (${loc.riskLevel})",
                    42f,
                    y,
                    bodyPaint
                )
                y += 13f
            }
        }
        y += 14f
        if (y < 790f) {
            c.drawText("3. Transparency Notice", 36f, y, headPaint)
            y += 14f
            c.drawText("All seeded records are labeled DEMO. Bin sensors & vehicle tracks are SIMULATED. Weather/AQI via LIVE Open-Meteo.", 42f, y, subPaint)
        }

        doc.finishPage(page)
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(dir, "NaviMumbai_Sustainability_Report_${System.currentTimeMillis()}.pdf")
        FileOutputStream(file).use { doc.writeTo(it) }
        doc.close()
        return file
    }

    fun shareFile(context: Context, file: File, mimeType: String, chooserTitle: String) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, chooserTitle))
    }

    fun shareText(context: Context, text: String, title: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(intent, title))
    }

    fun printPdfFile(context: Context, pdfFile: File) {
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
        val adapter = object : PrintDocumentAdapter() {
            override fun onLayout(
                oldAttributes: PrintAttributes?,
                newAttributes: PrintAttributes,
                cancellationSignal: CancellationSignal?,
                callback: LayoutResultCallback,
                extras: Bundle?
            ) {
                if (cancellationSignal?.isCanceled == true) {
                    callback.onLayoutCancelled()
                    return
                }
                val info = PrintDocumentInfo.Builder(pdfFile.name)
                    .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                    .build()
                callback.onLayoutFinished(info, true)
            }

            override fun onWrite(
                pages: Array<out PageRange>?,
                destination: ParcelFileDescriptor,
                cancellationSignal: CancellationSignal?,
                callback: WriteResultCallback
            ) {
                runCatching {
                    pdfFile.inputStream().use { input ->
                        FileOutputStream(destination.fileDescriptor).use { output ->
                            input.copyTo(output)
                        }
                    }
                    callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                }.onFailure {
                    callback.onWriteFailed(it.localizedMessage)
                }
            }
        }
        printManager.print("NaviMumbaiSmartWasteReport", adapter, null)
    }
}
