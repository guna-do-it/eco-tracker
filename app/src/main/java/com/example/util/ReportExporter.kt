package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.example.data.EmissionReading
import com.example.data.Vehicle
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ReportExporter {

    private fun reportsDir(context: Context): File {
        val dir = File(context.cacheDir, "reports")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    fun exportCsvAndShare(
        context: Context,
        vehicles: List<Vehicle>,
        readings: List<EmissionReading>,
        isSampleData: Boolean,
    ): Result<String> {
        return try {
            val timestamp = SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(Date())
            val file = File(reportsDir(context), "ecotrack_report_$timestamp.csv")
            val sb = StringBuilder()
            sb.appendLine("# EcoTrack Vehicle Pollution Report${if (isSampleData) " (SAMPLE PREVIEW DATA)" else ""}")
            sb.appendLine("# Generated: ${SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date())}")
            sb.appendLine()
            sb.appendLine("Reg Number,Owner,Manufacturer,Model,Fuel Type,Year,Device ID,Device Status,Last CO2 (g/km),Emission Status,Simulated")
            vehicles.forEach { v ->
                sb.appendLine(
                    "\"${v.regNumber}\",\"${v.ownerName}\",\"${v.manufacturer}\",\"${v.model}\",${v.fuelType},${v.manufacturingYear},\"${v.deviceId}\",${v.deviceStatus},${"%.1f".format(v.lastCo2)},${v.lastStatus},${v.simulatedData}"
                )
            }
            sb.appendLine()
            sb.appendLine("Reading Reg No,Fuel,CO (ppm),CO2 (g/km),NOx (ppm),HC (ppm),PM2.5 (ug/m3),Limit,Status,Simulated")
            readings.forEach { r ->
                sb.appendLine(
                    "\"${r.regNumber}\",${r.fuelType},${"%.2f".format(r.co)},${"%.1f".format(r.co2)},${"%.2f".format(r.nox)},${"%.1f".format(r.hc)},${"%.1f".format(r.pm25)},${"%.1f".format(r.dailyLimit)},${r.status},${r.simulatedData}"
                )
            }
            file.writeText(sb.toString())
            shareFile(context, file, "text/csv", "Share EcoTrack CSV Report")
            Result.success(file.name)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun exportPdfAndShare(
        context: Context,
        vehicles: List<Vehicle>,
        readings: List<EmissionReading>,
        isSampleData: Boolean,
    ): Result<String> {
        return try {
            val timestamp = SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(Date())
            val file = File(reportsDir(context), "ecotrack_report_$timestamp.pdf")

            val pdf = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
            val page = pdf.startPage(pageInfo)
            val canvas = page.canvas

            val headerPaint = Paint().apply {
                color = Color.rgb(13, 92, 58)
                textSize = 20f
                isFakeBoldText = true
            }
            val subPaint = Paint().apply {
                color = Color.rgb(79, 97, 90)
                textSize = 11f
            }
            val sectionPaint = Paint().apply {
                color = Color.rgb(15, 37, 55)
                textSize = 13f
                isFakeBoldText = true
            }
            val bodyPaint = Paint().apply {
                color = Color.rgb(24, 34, 30)
                textSize = 9.5f
            }

            var y = 48f
            canvas.drawText("EcoTrack - Vehicle Pollution Monitoring Report", 36f, y, headerPaint)
            y += 18f
            val dateStr = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.US).format(Date())
            val modeLabel = if (isSampleData) " | SAMPLE PREVIEW DATA" else " | LIVE DATABASE"
            canvas.drawText("Generated: $dateStr$modeLabel", 36f, y, subPaint)
            y += 28f

            canvas.drawText("Registered Fleet Summary (${vehicles.size} vehicles)", 36f, y, sectionPaint)
            y += 18f
            canvas.drawText("Reg Number         Fuel      Model                    CO2 (g/km)   Status", 36f, y, bodyPaint)
            y += 12f
            vehicles.take(18).forEach { v ->
                val line = String.format(
                    Locale.US,
                    "%-18s %-9s %-24s %-12.1f %s",
                    v.regNumber.take(16),
                    v.fuelType.take(8),
                    "${v.manufacturer} ${v.model}".take(22),
                    v.lastCo2,
                    v.lastStatus.uppercase()
                )
                canvas.drawText(line, 36f, y, bodyPaint)
                y += 14f
            }

            y += 18f
            canvas.drawText("Recent Emission Readings (${readings.size} entries)", 36f, y, sectionPaint)
            y += 18f
            readings.take(14).forEach { r ->
                val line = "${r.regNumber}  |  CO2: ${"%.1f".format(r.co2)} g/km  CO: ${"%.1f".format(r.co)} ppm  NOx: ${"%.1f".format(r.nox)}  PM2.5: ${"%.1f".format(r.pm25)}  [${r.status.uppercase()}]"
                canvas.drawText(line, 36f, y, bodyPaint)
                y += 14f
            }

            pdf.finishPage(page)
            FileOutputStream(file).use { pdf.writeTo(it) }
            pdf.close()

            shareFile(context, file, "application/pdf", "Share EcoTrack PDF Report")
            Result.success(file.name)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun shareFile(context: Context, file: File, mimeType: String, chooserTitle: String) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(intent, chooserTitle).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }
}
