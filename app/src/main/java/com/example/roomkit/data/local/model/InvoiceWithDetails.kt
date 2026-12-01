package com.example.roomkit.data.local.model

import androidx.room.Embedded
import com.example.roomkit.data.local.entity.InvoiceEntity

data class InvoiceWithDetails(
    @Embedded
    val invoice: InvoiceEntity,
    val tenantName: String,
    val tenantPhone: String,
    val roomNumber: String,
    val buildingName: String
)