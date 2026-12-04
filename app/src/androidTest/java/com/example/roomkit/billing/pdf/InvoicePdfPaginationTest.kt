package com.example.roomkit.billing.pdf

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.pdf.PdfDocument
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/** Checks the platform PDF writer/reader on a device; Robolectric tests cover the canvas and QR. */
@RunWith(AndroidJUnit4::class)
class InvoicePdfPaginationTest {
    @Test
    fun invoicesAndReceiptsExportExactlyOnePhysicalPageOnBothPaperSizes() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val qr = Bitmap.createBitmap(100, 100, Bitmap.Config.ARGB_8888).apply { eraseColor(Color.BLACK) }
        try {
            for (paper in InvoicePaperSize.values()) {
                for (paid in listOf(false, true)) {
                    val base = InvoicePdfFixtures.model(paid)
                    val cases = listOf(base, base.copy(
                        payments = (1..20).map {
                            PaymentPdfItem(it.toLong(), "Dec 04, 2026", "CASH", "Payment details. ".repeat(30), if (paid) 22_250L else 5_000L)
                        },
                        discountReason = "Agreed adjustment. ".repeat(120)
                    ))
                    for (model in cases) {
                        val file = File.createTempFile("roomkit-one-page-", ".pdf", context.cacheDir)
                        try {
                            val pdf = PdfDocument()
                            try {
                                val fit = InvoicePdfGenerator.renderDocument(context, pdf, model, paper, if (paid) null else qr)
                                assertEquals(1, pdf.pages.size)
                                assertTrue(fit.fittedBottom <= fit.availableBottom + .01f)
                                file.outputStream().use { pdf.writeTo(it) }
                            } finally {
                                pdf.close()
                            }
                            ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY).use { fd ->
                                PdfRenderer(fd).use { reader ->
                                    assertEquals(1, reader.pageCount)
                                    reader.openPage(0).use { page ->
                                        assertEquals(paper.width, page.width)
                                        assertEquals(paper.height, page.height)
                                    }
                                }
                            }
                        } finally {
                            file.delete()
                        }
                    }
                }
            }
        } finally {
            qr.recycle()
        }
    }
}
