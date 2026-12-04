package com.example.roomkit.billing.pdf

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [30])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class InvoicePdfSinglePageTest {
    private val context: Context get() = RuntimeEnvironment.getApplication()

    @Test
    fun receiptWithTwoPaymentsKeepsNotesOnTheSamePageForA4AndA5() {
        for (paper in InvoicePaperSize.values()) {
            drawAndCheck(model(paid = true), paper, "receipt-two-payments")
        }
    }

    @Test
    fun invoiceWithQrAndLongPaymentNotesFitsBothPaperSizes() {
        val matrix = QRCodeWriter().encode(
            QR_PAYLOAD, BarcodeFormat.QR_CODE, 800, 800, mapOf(EncodeHintType.MARGIN to 4)
        )
        val pixels = IntArray(matrix.width * matrix.height) { i ->
            if (matrix[i % matrix.width, i / matrix.width]) Color.BLACK else Color.WHITE
        }
        val qr = Bitmap.createBitmap(pixels, matrix.width, matrix.height, Bitmap.Config.ARGB_8888)
        try {
            val invoice = model(paid = false).copy(
                tenantName = "Test Tenant Alpha with a longer registered name",
                discountReason = "A service adjustment agreed with the tenant. ".repeat(12)
            )
            for (paper in InvoicePaperSize.values()) {
                drawAndCheck(invoice, paper, "invoice-qr", qr)
            }
        } finally {
            qr.recycle()
        }
    }

    @Test
    fun allAdditionalPaymentsAndLongTextAreMeasuredWithoutSectionHeightLimits() {
        val base = model(paid = true)
        val payments = (1..20).map { i ->
            PaymentPdfItem(
                i.toLong(), "Dec 04, 2026", "CASH",
                "Payment allocation details for the tenant. ".repeat(12),
                22_250L, "REF-$i"
            )
        }
        for (paper in InvoicePaperSize.values()) {
            val short = drawAndCheck(base, paper, "receipt-short")
            val long = drawAndCheck(
                base.copy(payments = payments, discountReason = "Agreed adjustment. ".repeat(120)),
                paper, "receipt-long-history"
            )
            assertTrue("Additional history must remain in the measured content", long.contentBottom > short.contentBottom)
            assertTrue("Long documents must shrink instead of adding pages", long.scale < short.scale)
        }
    }

    @Test
    fun fittingPreservesShortLayoutsAndKeepsTallLayoutsAboveTheFooter() {
        for (paper in InvoicePaperSize.values()) {
            val short = InvoicePdfGenerator.SinglePageFit.calculate(paper, 600f)
            assertEquals(1f, short.scale, 0f)
            assertEquals(0f, short.offsetX, 0f)
            assertEquals(0f, short.offsetY, 0f)
            for (height in listOf(850f, 1_500f, 10_000f, 100_000f)) {
                val fit = InvoicePdfGenerator.SinglePageFit.calculate(paper, height)
                assertTrue(fit.scale > 0f && fit.scale <= 1f)
                assertTrue(fit.fittedBottom <= fit.availableBottom + .01f)
                assertEquals(18f, fit.offsetY + 18f * fit.scale, .01f)
            }
        }
    }

    private fun drawAndCheck(
        model: InvoicePdfModel,
        paper: InvoicePaperSize,
        name: String,
        qr: Bitmap? = null
    ): InvoicePdfGenerator.SinglePageFit {
        val bitmap = Bitmap.createBitmap(paper.width * 3, paper.height * 3, Bitmap.Config.ARGB_8888)
        try {
            val canvas = Canvas(bitmap)
            canvas.scale(3f, 3f)
            val fit = InvoicePdfGenerator.drawDocument(
                context, canvas, model, paper, qr,
                if (qr != null) "CHANDAVITH SOVANN" else null,
                if (qr != null) "ABA Bank" else null
            )
            assertTrue("Last content must stay above footer", fit.fittedBottom <= fit.availableBottom + .01f)
            if (qr != null) {
                val pixels = IntArray(bitmap.width * bitmap.height)
                bitmap.getPixels(pixels, 0, bitmap.width, 0, 0, bitmap.width, bitmap.height)
                val binary = com.google.zxing.BinaryBitmap(com.google.zxing.common.HybridBinarizer(
                    com.google.zxing.RGBLuminanceSource(bitmap.width, bitmap.height, pixels)
                ))
                val decoded = com.google.zxing.qrcode.QRCodeReader().decode(
                    binary, mapOf(com.google.zxing.DecodeHintType.TRY_HARDER to true)
                )
                assertEquals(QR_PAYLOAD, decoded.text)
            }
            System.getProperty("roomkit.pdfEvidenceDir")?.let { directory ->
                File(directory).mkdirs()
                File(directory, "$name-${paper.name}.png").outputStream().use {
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)
                }
            }
            return fit
        } finally {
            bitmap.recycle()
        }
    }

    private fun model(paid: Boolean) = InvoicePdfFixtures.model(paid)

    private companion object {
        const val QR_PAYLOAD = "RoomKit single page QR verification: " +
            "0123456789012345678901234567890123456789012345678901234567890123456789012345678901234567890123456789"
    }
}
