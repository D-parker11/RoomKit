package com.example.roomkit.data.local.model

import androidx.room.Embedded
import androidx.room.Relation
import com.example.roomkit.data.local.entity.InvoiceEntity
import com.example.roomkit.data.local.entity.PaymentEntity

/** Read-only projection; not a new table. */
data class AccountInvoiceWithPayments(
    @Embedded val invoice: InvoiceEntity,
    @Relation(parentColumn = "invoiceId", entityColumn = "invoiceId")
    val payments: List<PaymentEntity>
)
