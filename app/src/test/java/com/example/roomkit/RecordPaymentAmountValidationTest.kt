package com.example.roomkit

import android.view.View
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle
import com.example.roomkit.databinding.BottomSheetRecordPaymentBinding
import com.example.roomkit.ui.billing.RecordPaymentBottomSheet
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [30])
class RecordPaymentAmountValidationTest {
    @Test
    fun typingOverBalanceShowsInlineErrorAndBlocksSaveUntilCorrected() = withPaymentForm { sheet, b ->
        val expected = sheet.getString(
            R.string.payment_amount_exceeds_outstanding, "345,000 ៛"
        )
        // Both the reported input and one riel over the limit must fail before Save is tapped.
        for (input in listOf("3450001", "345001")) {
            b.etPaymentAmount.setText(input)
            assertEquals(expected, b.tilPaymentAmount.error?.toString())
            assertFalse(b.btnSavePayment.isEnabled)
            assertTrue(b.etPaymentAmount.isEnabled)
            assertEquals(View.GONE, b.tvBalanceAfterPayment.visibility)
        }

        b.etPaymentAmount.setText("345000")
        assertNull(b.tilPaymentAmount.error)
        assertTrue(b.btnSavePayment.isEnabled)
        assertEquals(View.VISIBLE, b.tvBalanceAfterPayment.visibility)

        b.etPaymentAmount.setText("300000")
        assertNull(b.tilPaymentAmount.error)
        assertTrue(b.btnSavePayment.isEnabled)
        assertTrue(b.tvBalanceAfterPayment.text.contains("45,000"))

        b.etPaymentAmount.setText("345001")
        b.btnFullBalance.performClick()
        assertEquals("345000", b.etPaymentAmount.text.toString())
        assertNull(b.tilPaymentAmount.error)
        assertTrue(b.btnSavePayment.isEnabled)
    }

    @Test
    fun emptyZeroAndOverflowAmountsCannotBeSavedAndBusyStateStaysDisabled() = withPaymentForm { sheet, b ->
        b.etPaymentAmount.setText("")
        assertNull(b.tilPaymentAmount.error)
        assertFalse(b.btnSavePayment.isEnabled)

        for (input in listOf("0", "999999999999999999999999999999")) {
            b.etPaymentAmount.setText(input)
            assertEquals(
                sheet.getString(R.string.payment_amount_invalid),
                b.tilPaymentAmount.error?.toString()
            )
            assertFalse(b.btnSavePayment.isEnabled)
        }

        b.etPaymentAmount.setText("1")
        assertTrue(b.btnSavePayment.isEnabled)
        sheet.setField("previewBusy", true)
        sheet.invokePrivate("updateControls")
        assertFalse(b.btnSavePayment.isEnabled)
        b.etPaymentAmount.setText("345000")
        assertFalse(b.btnSavePayment.isEnabled)
        sheet.setField("previewBusy", false)
        sheet.invokePrivate("updateControls")
        assertTrue(b.btnSavePayment.isEnabled)

        // Restored text is checked again after the outstanding balance has loaded.
        sheet.setField("loaded", false)
        b.etPaymentAmount.setText("3450001")
        assertNull(b.tilPaymentAmount.error)
        assertFalse(b.btnSavePayment.isEnabled)
        sheet.setField("loaded", true)
        sheet.invokePrivate("updateBalancePreview")
        sheet.invokePrivate("updateControls")
        assertFalse(b.tilPaymentAmount.error.isNullOrBlank())
        assertFalse(b.btnSavePayment.isEnabled)
    }

    private fun withPaymentForm(block: (RecordPaymentBottomSheet, BottomSheetRecordPaymentBinding) -> Unit) {
        val controller = Robolectric.buildActivity(FragmentActivity::class.java)
        controller.get().setTheme(R.style.Theme_RoomKit)
        val activity = controller.setup().get()
        val sheet = RecordPaymentBottomSheet()
        try {
            // Attach for resources/ViewModel ownership, but do not start invoice loading or saving.
            activity.supportFragmentManager.beginTransaction()
                .add(sheet, "payment-validation")
                .setMaxLifecycle(sheet, Lifecycle.State.CREATED)
                .commitNow()
            val root = sheet.onCreateView(activity.layoutInflater, null, null)
            val binding = BottomSheetRecordPaymentBinding.bind(root)
            sheet.setField("remainingBalanceKhr", 345_000L)
            sheet.setField("loaded", true)
            sheet.invokePrivate("setupAmountInput")
            sheet.invokePrivate("updateBalancePreview")
            sheet.invokePrivate("updateControls")
            block(sheet, binding)
        } finally {
            sheet.onDestroyView()
            controller.pause().stop().destroy()
        }
    }

    private fun RecordPaymentBottomSheet.setField(name: String, value: Any) {
        javaClass.getDeclaredField(name).apply { isAccessible = true }.set(this, value)
    }

    private fun RecordPaymentBottomSheet.invokePrivate(name: String) {
        javaClass.getDeclaredMethod(name).apply { isAccessible = true }.invoke(this)
    }
}
