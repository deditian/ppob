package com.tian.ppob.data.db.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tables")
data class TableEntity(
    @PrimaryKey val tableId: Int,
    var tableNumber: String,
    var status: String = "AVAILABLE", // AVAILABLE, OCCUPIED
    var currentOrderId: String? = null
)
