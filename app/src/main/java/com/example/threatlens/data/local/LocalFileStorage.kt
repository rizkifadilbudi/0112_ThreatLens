package com.example.threatlens.data.local

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import com.example.threatlens.model.ReportDetail
import com.example.threatlens.model.SavedLocalFile
import com.example.threatlens.model.WatchlistItem
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class LocalFileStorage(private val context: Context) {

    private val exportDir: File
        get() = File(context.filesDir, "exports").apply {
            if (!exists()) mkdirs()
        }

    fun saveReportSummary(report: ReportDetail): File {
        val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val fileName = "Laporan_${report.idReport}_$timestamp.txt"
        val file = File(exportDir, fileName)

        val notesText = if (report.notes.isEmpty()) {
            "- Belum ada keterangan verifikasi dari Admin."
        } else {
            report.notes.joinToString("\n") { note ->
                "- [${note.keputusan.uppercase()}] ${note.adminNama ?: "Admin"} (${note.tanggalVerifikasi ?: "-"}): ${note.keterangan}"
            }
        }

        val content = buildString {
            appendLine("=== RINGKASAN LAPORAN ANCAMAN THREATLENS ===")
            appendLine("ID Laporan     : #${report.idReport}")
            appendLine("Judul          : ${report.judul}")
            appendLine("Kategori       : ${report.namaKategori ?: "-"}")
            appendLine("Target Ancaman : ${report.targetAncaman}")
            appendLine("Status         : ${report.status.uppercase()}")
            appendLine("Pelapor        : ${report.pelaporNama ?: "-"}")
            appendLine("Tanggal Lapor  : ${report.createdAt ?: "-"}")
            appendLine()
            appendLine("Deskripsi:")
            appendLine(report.deskripsi)
            appendLine()
            appendLine("Riwayat Keterangan Admin:")
            appendLine(notesText)
        }

        file.writeText(content)
        return file
    }

    fun saveWatchlistSummary(items: List<WatchlistItem>): File {
        val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val fileName = "Watchlist_$timestamp.txt"
        val file = File(exportDir, fileName)

        val content = buildString {
            appendLine("=== THREAT WATCHLIST TERVERIFIKASI (THREATLENS) ===")
            appendLine("Diekspor pada : ${SimpleDateFormat("dd MMM yyyy HH:mm", Locale.getDefault()).format(Date())}")
            appendLine("Total Entri   : ${items.size}")
            appendLine()
            if (items.isEmpty()) {
                appendLine("Belum ada indikator ancaman pada watchlist.")
            } else {
                items.forEachIndexed { idx, item ->
                    val aktifLabel = if (item.statusAktif) "AKTIF" else "NONAKTIF"
                    appendLine("${idx + 1}. ${item.indikatorAncaman}")
                    appendLine("   Jenis: ${item.jenisIndikator} | Bahaya: ${item.tingkatBahaya.uppercase()} | Status: $aktifLabel")
                }
            }
        }

        file.writeText(content)
        return file
    }

    fun listSavedFiles(): List<SavedLocalFile> {
        return exportDir.listFiles()
            ?.filter { it.isFile }
            ?.sortedByDescending { it.lastModified() }
            ?.map { file ->
                SavedLocalFile(
                    fileName = file.name,
                    lastModified = file.lastModified(),
                    sizeBytes = file.length(),
                    content = file.readText()
                )
            } ?: emptyList()
    }

    fun deleteSavedFile(fileName: String): Boolean {
        val file = File(exportDir, fileName)
        return file.exists() && file.delete()
    }

    fun copyUriToTempFile(uri: Uri): Pair<File, String>? {
        return try {
            val contentResolver = context.contentResolver
            val mimeType = contentResolver.getType(uri) ?: "image/jpeg"
            var fileName = "evidence_${System.currentTimeMillis()}.jpg"

            contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (cursor.moveToFirst() && nameIndex >= 0) {
                    val queriedName = cursor.getString(nameIndex)
                    if (!queriedName.isNullOrBlank()) {
                        fileName = queriedName
                    }
                }
            }

            val tempFile = File(context.cacheDir, "upload_${System.currentTimeMillis()}_$fileName")
            contentResolver.openInputStream(uri)?.use { input ->
                tempFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            } ?: return null

            tempFile to mimeType
        } catch (_: Exception) {
            null
        }
    }
}
