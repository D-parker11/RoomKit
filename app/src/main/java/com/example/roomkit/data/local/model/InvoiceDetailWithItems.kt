package com.example.roomkit.data.local.model

import androidx.room.Embedded
import androidx.room.Relation
import com.example.roomkit.data.local.entity.InvoiceItemEntity

/** Loaded by a Room @Transaction: header and items belong to the same snapshot. */
data class InvoiceDetailWithItems(
    @Embedded val detail: InvoiceWithDetails,
    @Relation(parentColumn = "invoiceId", entityColumn = "invoiceId")
    val items: List<InvoiceItemEntity>,
    @Relation(
        entity = com.example.roomkit.data.local.entity.InvoiceEntity::class,
        parentColumn = "tenancyId", entityColumn = "tenancyId"
    )
    val accountInvoices: List<AccountInvoiceWithPayments>
)
