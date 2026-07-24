package com.tian.ppob.ui.slideshow

import androidx.lifecycle.*
import com.tian.ppob.data.db.entities.OrderEntity
import com.tian.ppob.data.repository.ShoppingRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import java.util.*
import javax.inject.Inject

@HiltViewModel
class SlideshowViewModel @Inject constructor(
    private val repository: ShoppingRepository
) : ViewModel() {

    private val allOrders: LiveData<List<OrderEntity>> = repository.getAllOrders()

    val topProducts = repository.getTopProducts()
    val paymentStats = repository.getPaymentStats()

    val dailyRevenue = repository.getDailyRevenue(
        System.currentTimeMillis() - (7 * 24 * 60 * 60 * 1000) // Last 7 days
    )

    val reportSummary: LiveData<ReportSummary> = allOrders.map { orders ->
        val calendar = Calendar.getInstance()
        val today = calendar.get(Calendar.DAY_OF_YEAR)
        val currentYear = calendar.get(Calendar.YEAR)
        val currentMonth = calendar.get(Calendar.MONTH)

        val ordersToday = orders.filter {
            val orderCal = Calendar.getInstance().apply { timeInMillis = it.date }
            orderCal.get(Calendar.DAY_OF_YEAR) == today && orderCal.get(Calendar.YEAR) == currentYear
        }

        val ordersMonth = orders.filter {
            val orderCal = Calendar.getInstance().apply { timeInMillis = it.date }
            orderCal.get(Calendar.MONTH) == currentMonth && orderCal.get(Calendar.YEAR) == currentYear
        }

        ReportSummary(
            totalRevenueToday = ordersToday.sumOf { it.total },
            totalOrdersToday = ordersToday.size,
            totalRevenueMonth = ordersMonth.sumOf { it.total },
            totalOrdersMonth = ordersMonth.size,
            avgTransactionValue = if (ordersToday.isNotEmpty()) ordersToday.sumOf { it.total } / ordersToday.size else 0.0
        )
    }

    data class ReportSummary(
        val totalRevenueToday: Double,
        val totalOrdersToday: Int,
        val totalRevenueMonth: Double,
        val totalOrdersMonth: Int,
        val avgTransactionValue: Double
    )
}
