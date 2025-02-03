package com.tian.ppob.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.tian.ppob.data.db.entities.ShoppingItem


@Database(
    entities = [ShoppingItem::class] ,
    version = 1,
    exportSchema = false
)
abstract class ShoppingDatabase : RoomDatabase() {
    abstract fun getShoppingDao() : ShoppingDao
}