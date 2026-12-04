package com.example.roomkit.billing.pdf

import com.example.roomkit.billing.InvoiceAccountBalance
import com.example.roomkit.data.local.entity.InvoiceItemEntity

object InvoicePdfFixtures {
    fun model(paid: Boolean): InvoicePdfModel {
        val paidAmount = if (paid) 445_000L else 100_000L
        val balance = 445_000L - paidAmount
        val items = listOf(
            InvoiceItemEntity(1L, "RENT", "Room rent", 1L, "FIXED", 400_000L, 400_000L, 0),
            InvoiceItemEntity(1L, "ELECTRICITY", "Electricity", 15L, "kWh", 1_000L, 15_000L, 1),
            InvoiceItemEntity(1L, "WATER", "Fixed water", 1L, "FIXED", 20_000L, 20_000L, 2),
            InvoiceItemEntity(1L, "RUBBISH", "Rubbish fee", 1L, "FIXED", 10_000L, 10_000L, 3)
        )
        val payments = listOf(
            PaymentPdfItem(1L, "Dec 04, 2026", "CASH", "Allocation from 100,000 received through invoice #1.", 100_000L)
        ) + if (paid) listOf(
            PaymentPdfItem(2L, "Dec 04, 2026", "CASH", "Allocation from 345,000 received through invoice #1.", 345_000L)
        ) else emptyList()
        return InvoicePdfModel(
            invoiceId = 1L, invoiceNumberFormatted = "#INV-0001",
            billingPeriodFormatted = "Dec 2026", status = if (paid) "PAID" else "PARTIALLY_PAID",
            issueDateFormatted = "Dec 04, 2026", dueDateFormatted = "Jan 05, 2027",
            tenantName = "Test Tenant Alpha", tenantPhone = "012345678",
            buildingName = "Suzuki", roomNumber = "GA-301",
            rentKhr = 400_000L, electricityUsage = 15L, electricityRateKhr = 1_000L,
            electricityChargeKhr = 15_000L, isWaterMetered = false,
            waterUsage = null, waterRateKhr = null, waterChargeKhr = 20_000L,
            rubbishFeeKhr = 10_000L, utilitySubtotalKhr = 45_000L,
            totalKhr = 445_000L, amountPaidKhr = paidAmount, balanceKhr = balance,
            accountBalance = InvoiceAccountBalance(0L, balance, 0L, balance, paidAmount),
            billingPeriodDates = "2026-12-01 – 2026-12-31", items = items, payments = payments
        )
    }
}
