package com.tian.ppob.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.tian.ppob.data.db.entities.OrderEntity
import com.tian.ppob.data.db.entities.OrderItemEntity
import com.tian.ppob.data.db.entities.ShoppingItem


@Database(
    entities = [ShoppingItem::class, OrderEntity::class, OrderItemEntity::class],
    version = 3,
    exportSchema = false
)
abstract class ShoppingDatabase : RoomDatabase() {
    abstract fun getShoppingDao() : ShoppingDao
}