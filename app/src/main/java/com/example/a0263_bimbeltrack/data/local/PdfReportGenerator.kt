package com.example.a0263_bimbeltrack.data.local

import android.content.ActivityNotFoundException
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import com.example.a0263_bimbeltrack.data.model.LaporanSiswaData
import com.example.a0263_bimbeltrack.data.model.LaporanTentorData
import com.example.a0263_bimbeltrack.domain.util.IdentityFormatter
import java.io.File
import java.io.FileOutputStream
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

// Informasi berkas PDF yang berhasil disimpan pada penyimpanan lokal perangkat
data class SavedPdfFile(
    val fileName: String,
    val displayPath: String,
    val uri: Uri
)

// Generator berkas laporan PDF lokal memakai PdfDocument Android dan Scoped Storage (SRS Bab 3.5 & 5.2)
class PdfReportGenerator(private val context: Context) {

    private val pageWidth = 595
    private val pageHeight = 842
    private val marginX = 36f
    private val bottomLimit = 785f

    // Menyusun dan menyimpan berkas PDF Laporan Perkembangan Belajar Siswa (SRS REQ-19)
    fun generateLaporanSiswa(data: LaporanSiswaData): SavedPdfFile {
        val document = PdfDocument()
        val timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"))
        val printDate = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm"))
        val fileName = "BimbelTrack_Laporan_Siswa_${timestamp}.pdf"

        var pageNumber = 1
        var page = document.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
        var canvas = page.canvas

        // Gambar kop dokumen berwarna biru indigo lembut
        var y = drawHeader(
            canvas = canvas,
            title = "BimbelTrack",
            subtitle = "Laporan Perkembangan Belajar Siswa",
            printDate = printDate
        )

        // Gambar informasi identitas Siswa beserta kode dinamis SIS-XXXX
        y = drawSectionTitle(canvas, "Identitas Siswa", y)
        y = drawKeyValue(canvas, "Kode Siswa", IdentityFormatter.formatSiswaCode(data.siswa.id), y)
        y = drawKeyValue(canvas, "Nama Lengkap", data.siswa.namaLengkap.ifBlank { "-" }, y)
        y = drawKeyValue(canvas, "Email", data.siswa.email.ifBlank { "-" }, y)
        y += 10f

        // Gambar kotak ringkasan kehadiran dan rata-rata nilai
        val avgText = data.ringkasan.rataRataNilai?.let { String.format("%.2f", it) } ?: "-"
        y = drawSummaryBox(
            canvas = canvas,
            yStart = y,
            metrics = listOf(
                "Sesi Selesai" to "${data.ringkasan.totalSesiSelesai}",
                "Hadir / Izin / Alpa" to "${data.ringkasan.totalHadir} / ${data.ringkasan.totalIzin} / ${data.ringkasan.totalAlpa}",
                "Rata-Rata Nilai" to avgText
            )
        )

        y = drawSectionTitle(canvas, "Riwayat Sesi & Evaluasi Belajar", y + 10f)

        if (data.riwayat.isEmpty()) {
            y = drawBodyLine(canvas, "Belum ada sesi berstatus Selesai yang dapat ditampilkan.", y)
        } else {
            data.riwayat.forEachIndexed { index, item ->
                // Pindah halaman baru jika ruang bawah tidak mencukupi
                if (y > bottomLimit - 72f) {
                    drawFooter(canvas, pageNumber)
                    document.finishPage(page)
                    pageNumber++
                    page = document.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
                    canvas = page.canvas
                    y = 48f
                }

                val nilaiLabel = item.nilaiLatihan?.toString() ?: "-"
                val kehadiran = item.statusKehadiran ?: "-"
                val tentorLabel = buildString {
                    append(item.namaTentor)
                    if (!item.gelarAkademik.isNullOrBlank()) append(" (${item.gelarAkademik})")
                    if (item.tentorId > 0) append(" [${IdentityFormatter.formatTentorCode(item.tentorId)}]")
                }
                y = drawSessionCard(
                    canvas = canvas,
                    yStart = y,
                    title = "${index + 1}. ${item.namaProgram} (${item.kategoriMapel})",
                    line1 = "Tanggal: ${item.tanggal} | ${item.jamMulai}-${item.jamSelesai} (${item.metodeBelajar}) | Tentor: $tentorLabel",
                    line2 = "Kehadiran: $kehadiran | Nilai Latihan: $nilaiLabel",
                    line3 = "Catatan: ${item.catatanEvaluasi?.ifBlank { "-" } ?: "-"}"
                )
            }
        }

        drawFooter(canvas, pageNumber)
        document.finishPage(page)

        return saveDocumentToStorage(document, fileName)
    }

    // Menyusun dan menyimpan berkas PDF Laporan Rekapitulasi Mengajar Tentor (SRS REQ-20)
    fun generateLaporanTentor(data: LaporanTentorData): SavedPdfFile {
        val document = PdfDocument()
        val timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"))
        val printDate = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm"))
        val fileName = "BimbelTrack_Rekap_Tentor_${timestamp}.pdf"

        var pageNumber = 1
        var page = document.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
        var canvas = page.canvas

        var y = drawHeader(
            canvas = canvas,
            title = "BimbelTrack",
            subtitle = "Laporan Rekapitulasi Kegiatan Mengajar Tentor",
            printDate = printDate
        )

        y = drawSectionTitle(canvas, "Identitas Tentor", y)
        y = drawKeyValue(canvas, "Kode Tentor", IdentityFormatter.formatTentorCode(data.tentor.id), y)
        y = drawKeyValue(canvas, "Nama & Gelar", "${data.tentor.namaLengkap} (${data.tentor.gelarAkademik})", y)
        y = drawKeyValue(canvas, "Keahlian Mapel", data.tentor.keahlianMapel.ifBlank { "-" }, y)
        y = drawKeyValue(canvas, "Kontak", data.tentor.kontakTelepon.ifBlank { "-" }, y)
        y += 10f

        y = drawSummaryBox(
            canvas = canvas,
            yStart = y,
            metrics = listOf(
                "Total Program" to "${data.ringkasan.totalProgram}",
                "Sesi Terlaksana" to "${data.ringkasan.totalSesiTerlaksana}",
                "Siswa Diajar" to "${data.ringkasan.totalSiswaUnik}"
            )
        )

        y = drawSectionTitle(canvas, "Daftar Sesi Mengajar Terlaksana", y + 10f)

        if (data.riwayat.isEmpty()) {
            y = drawBodyLine(canvas, "Belum ada sesi mengajar berstatus Selesai.", y)
        } else {
            data.riwayat.forEachIndexed { index, item ->
                if (y > bottomLimit - 72f) {
                    drawFooter(canvas, pageNumber)
                    document.finishPage(page)
                    pageNumber++
                    page = document.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
                    canvas = page.canvas
                    y = 48f
                }

                val nilaiLabel = item.nilaiLatihan?.toString() ?: "-"
                val kehadiran = item.statusKehadiran ?: "-"
                val siswaLabel = buildString {
                    append(item.namaSiswa)
                    if (item.siswaId > 0) append(" [${IdentityFormatter.formatSiswaCode(item.siswaId)}]")
                    if (!item.emailSiswa.isNullOrBlank()) append(" - ${item.emailSiswa}")
                }
                y = drawSessionCard(
                    canvas = canvas,
                    yStart = y,
                    title = "${index + 1}. ${item.namaProgram} — Siswa: $siswaLabel",
                    line1 = "Tanggal: ${item.tanggal} | ${item.jamMulai}-${item.jamSelesai} (${item.metodeBelajar})",
                    line2 = "Kehadiran: $kehadiran | Nilai Latihan: $nilaiLabel",
                    line3 = "Catatan: ${item.catatanEvaluasi?.ifBlank { "-" } ?: "-"}"
                )
            }
        }

        drawFooter(canvas, pageNumber)
        document.finishPage(page)

        return saveDocumentToStorage(document, fileName)
    }

    // Membuka kembali file PDF yang sudah disimpan menggunakan aplikasi pembaca PDF di perangkat (SRS REQ-21)
    fun openPdf(uri: Uri): Result<Unit> {
        return try {
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/pdf")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            val chooser = Intent.createChooser(intent, "Buka Laporan PDF dengan").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
            Result.success(Unit)
        } catch (_: ActivityNotFoundException) {
            Result.failure(Exception("Tidak ditemukan aplikasi pembaca PDF pada perangkat ini."))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Gagal membuka berkas PDF."))
        }
    }

    // Menyimpan dokumen PDF ke folder Documents aplikasi (FileProvider) dan salinan ke Documents publik pada Android 10+
    private fun saveDocumentToStorage(document: PdfDocument, fileName: String): SavedPdfFile {
        try {
            val baseDir = context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS) ?: context.filesDir
            val folder = File(baseDir, "BimbelTrack")
            if (!folder.exists()) {
                folder.mkdirs()
            }
            val privateFile = File(folder, fileName)
            FileOutputStream(privateFile).use { output ->
                document.writeTo(output)
            }

            // Pada Android 10+ (API 29+), simpan juga salinan ke folder publik Documents/BimbelTrack via MediaStore (Scoped Storage)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                runCatching {
                    val values = ContentValues().apply {
                        put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                        put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf")
                        put(
                            MediaStore.MediaColumns.RELATIVE_PATH,
                            "${Environment.DIRECTORY_DOCUMENTS}/BimbelTrack"
                        )
                    }
                    val resolver = context.contentResolver
                    val publicUri = resolver.insert(MediaStore.Files.getContentUri("external"), values)
                    if (publicUri != null) {
                        resolver.openOutputStream(publicUri)?.use { out ->
                            privateFile.inputStream().use { input -> input.copyTo(out) }
                        }
                    }
                }
            }

            val fileProviderUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                privateFile
            )

            return SavedPdfFile(
                fileName = fileName,
                displayPath = "Documents/BimbelTrack/$fileName",
                uri = fileProviderUri
            )
        } finally {
            document.close()
        }
    }

    // --- Helper gambar elemen visual PDF ---
    private fun drawHeader(canvas: Canvas, title: String, subtitle: String, printDate: String): Float {
        val bgPaint = Paint().apply { color = Color.parseColor("#1E3A8A") }
        canvas.drawRoundRect(RectF(marginX, 28f, pageWidth - marginX, 108f), 12f, 12f, bgPaint)

        val titlePaint = Paint().apply {
            color = Color.WHITE
            textSize = 20f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val subPaint = Paint().apply {
            color = Color.parseColor("#DBEAFE")
            textSize = 12f
            isAntiAlias = true
        }
        val datePaint = Paint().apply {
            color = Color.parseColor("#BFDBFE")
            textSize = 9.5f
            isAntiAlias = true
        }

        canvas.drawText(title, marginX + 18f, 58f, titlePaint)
        canvas.drawText(subtitle, marginX + 18f, 78f, subPaint)
        canvas.drawText("Dicetak pada: $printDate WIB", marginX + 18f, 96f, datePaint)
        return 128f
    }

    private fun drawSectionTitle(canvas: Canvas, title: String, y: Float): Float {
        val paint = Paint().apply {
            color = Color.parseColor("#1E3A8A")
            textSize = 13f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        canvas.drawText(title, marginX, y, paint)
        val linePaint = Paint().apply {
            color = Color.parseColor("#CBD5E1")
            strokeWidth = 1f
        }
        canvas.drawLine(marginX, y + 5f, pageWidth - marginX, y + 5f, linePaint)
        return y + 20f
    }

    private fun drawKeyValue(canvas: Canvas, label: String, value: String, y: Float): Float {
        val labelPaint = Paint().apply {
            color = Color.parseColor("#475569")
            textSize = 10.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val valuePaint = Paint().apply {
            color = Color.parseColor("#0F172A")
            textSize = 10.5f
            isAntiAlias = true
        }
        canvas.drawText("$label:", marginX, y, labelPaint)
        canvas.drawText(truncateText(value, 68), marginX + 110f, y, valuePaint)
        return y + 16f
    }

    private fun drawSummaryBox(canvas: Canvas, yStart: Float, metrics: List<Pair<String, String>>): Float {
        val boxPaint = Paint().apply { color = Color.parseColor("#EFF6FF") }
        val borderPaint = Paint().apply {
            color = Color.parseColor("#BFDBFE")
            style = Paint.Style.STROKE
            strokeWidth = 1f
        }
        val rect = RectF(marginX, yStart, pageWidth - marginX, yStart + 52f)
        canvas.drawRoundRect(rect, 8f, 8f, boxPaint)
        canvas.drawRoundRect(rect, 8f, 8f, borderPaint)

        val colWidth = (pageWidth - 2 * marginX) / metrics.size
        val labelPaint = Paint().apply {
            color = Color.parseColor("#475569")
            textSize = 9.5f
            isAntiAlias = true
        }
        val valPaint = Paint().apply {
            color = Color.parseColor("#1D4ED8")
            textSize = 13f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }

        metrics.forEachIndexed { idx, (label, value) ->
            val x = marginX + idx * colWidth + 14f
            canvas.drawText(label, x, yStart + 20f, labelPaint)
            canvas.drawText(value, x, yStart + 39f, valPaint)
        }
        return yStart + 66f
    }

    private fun drawSessionCard(
        canvas: Canvas,
        yStart: Float,
        title: String,
        line1: String,
        line2: String,
        line3: String
    ): Float {
        val bgPaint = Paint().apply { color = Color.parseColor("#F8FAFC") }
        val borderPaint = Paint().apply {
            color = Color.parseColor("#E2E8F0")
            style = Paint.Style.STROKE
            strokeWidth = 1f
        }
        val cardHeight = 64f
        val rect = RectF(marginX, yStart, pageWidth - marginX, yStart + cardHeight)
        canvas.drawRoundRect(rect, 6f, 6f, bgPaint)
        canvas.drawRoundRect(rect, 6f, 6f, borderPaint)

        val titlePaint = Paint().apply {
            color = Color.parseColor("#0F172A")
            textSize = 10.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val bodyPaint = Paint().apply {
            color = Color.parseColor("#334155")
            textSize = 9.5f
            isAntiAlias = true
        }

        canvas.drawText(truncateText(title, 82), marginX + 10f, yStart + 16f, titlePaint)
        canvas.drawText(truncateText(line1, 88), marginX + 10f, yStart + 31f, bodyPaint)
        canvas.drawText(truncateText(line2, 88), marginX + 10f, yStart + 44f, bodyPaint)
        canvas.drawText(truncateText(line3, 88), marginX + 10f, yStart + 57f, bodyPaint)
        return yStart + cardHeight + 8f
    }

    private fun drawBodyLine(canvas: Canvas, text: String, y: Float): Float {
        val paint = Paint().apply {
            color = Color.parseColor("#475569")
            textSize = 10.5f
            isAntiAlias = true
        }
        canvas.drawText(text, marginX, y, paint)
        return y + 18f
    }

    private fun drawFooter(canvas: Canvas, pageNumber: Int) {
        val footerPaint = Paint().apply {
            color = Color.parseColor("#94A3B8")
            textSize = 9f
            isAntiAlias = true
        }
        canvas.drawText(
            "Halaman $pageNumber — Dokumen resmi dihasilkan oleh aplikasi BimbelTrack",
            marginX,
            pageHeight - 24f,
            footerPaint
        )
    }

    private fun truncateText(text: String, maxChars: Int): String {
        return if (text.length > maxChars) text.take(maxChars - 3) + "..." else text
    }
}
