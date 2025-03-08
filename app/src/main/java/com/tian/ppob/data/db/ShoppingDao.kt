package com.tian.ppob.data.db

import androidx.lifecycle.LiveData
import androidx.room.*
import com.tian.ppob.data.db.entities.ShoppingItem
import com.tian.ppob.model.Product


@Dao
interface ShoppingDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: ShoppingItem)

    @Query("SELECT * FROM shopping_items e where e.item_name = :nameProduct LIMIT 1")
    suspend fun checkInsertName(nameProduct : String): ShoppingItem

    @Delete
    suspend fun delete(item: ShoppingItem)

    @Query("SELECT * FROM shopping_items")
    fun getAllShoppingItem(): LiveData<List<ShoppingItem>>

    @Query("SELECT * FROM shopping_items e where e.item_name = :nameProduct")
    fun getByNameProduct(nameProduct : String): LiveData<ShoppingItem>


}