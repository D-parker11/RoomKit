package com.example.roomkit.data.repository

import com.example.roomkit.billing.InvoiceItems
import com.example.roomkit.data.local.entity.InvoiceEntity
import com.roomkit.data.local.AppDatabase

/** Caller must be in the same database transaction as saving/issuing the header. */
internal suspend fun AppDatabase.writeDraftItems(invoice: InvoiceEntity) {
    check(invoice.status.trim().equals("DRAFT", true)) { "Only draft items can be changed." }
    check(invoice.invoiceId > 0L)
    val rows = InvoiceItems.fromInvoice(invoice)
    invoiceItemDao().deleteForDraft(invoice.invoiceId)
    invoiceItemDao().insertAll(rows)
}
