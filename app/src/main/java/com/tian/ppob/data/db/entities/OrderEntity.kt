package com.tian.ppob.data.db.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val orderId: String,
    val date: Long,
    val customerPhone: String,
    val customerEmail: String,
    val tableNo: String,
    val paymentMethod: String,
    val subtotal: Double,
    val tax: Double,
    val platformFee: Double,
    val rounding: Double,
    val total: Double,
    val cashReceived: Double = 0.0,
    val changeAmount: Double = 0.0,
    val isPaid: Boolean = true // Default true for direct payments
)

@Entity(tableName = "order_items")
data class OrderItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val parentOrderId: String,
    val name: String,
    val qty: Int,
    val price: Double,
    val note: String
)
