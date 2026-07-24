package com.tian.ppob.data.db.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey


@Entity(
    tableName = "shopping_items",
    indices = [Index(value = ["item_name"], unique = true)]
)
data class ShoppingItem(

    @ColumnInfo(name = "item_name")
    val name : String ,

    @ColumnInfo(name = "item_quantity")
    var quantity : Int,

    @ColumnInfo(name = "price")
    val price : Double,

    @ColumnInfo(name = "image")
    val image : String,

    @ColumnInfo(name = "description")
    val description : String,

    @ColumnInfo(name = "category")
    val category : String,
){
    @PrimaryKey(autoGenerate = true)
    var id: Int? =null
}

