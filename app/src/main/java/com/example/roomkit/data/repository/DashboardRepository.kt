package com.example.roomkit.data.repository


import com.example.roomkit.data.local.dao.BuildingDao
import com.example.roomkit.data.local.dao.InvoiceDao
import com.example.roomkit.data.local.dao.PaymentDao
import com.example.roomkit.data.local.dao.RoomDao
import com.example.roomkit.data.local.dao.TenancyDao
import com.example.roomkit.data.local.entity.BuildingEntity
import com.example.roomkit.data.local.entity.InvoiceEntity
import com.example.roomkit.data.local.entity.PaymentEntity
import com.example.roomkit.data.local.entity.RoomEntity
import com.example.roomkit.data.local.entity.TenancyEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

data class DashboardRawData(
    val buildings: List<BuildingEntity>,
    val rooms: List<RoomEntity>,
    val tenancies: List<TenancyEntity>,
    val invoices: List<InvoiceEntity>,
    val payments: List<PaymentEntity>
)

class DashboardRepository(
    private val buildingDao: BuildingDao,
    private val roomDao: RoomDao,
    private val tenancyDao: TenancyDao,
    private val invoiceDao: InvoiceDao,
    private val paymentDao: PaymentDao
) {
    fun observeDashboardData(): Flow<DashboardRawData> {
        return combine(
            buildingDao.observeAllBuildings(),
            roomDao.observeAllRooms(),
            tenancyDao.observeAllTenancies(),
            invoiceDao.observeAllInvoices(),
            paymentDao.observeAllPayments()
        ) { buildings, rooms, tenancies, invoices, payments ->
            DashboardRawData(buildings, rooms, tenancies, invoices, payments)
        }
    }
}