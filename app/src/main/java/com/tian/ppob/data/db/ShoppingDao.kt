package com.tian.ppob.data.db

import androidx.lifecycle.LiveData
import androidx.room.*
import com.tian.ppob.data.db.entities.ShoppingItem
import com.tian.ppob.model.Product
import com.tian.ppob.model.Resource


@Dao
interface ShoppingDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: ShoppingItem)

    @Query("SELECT * FROM shopping_items e where e.item_name = :nameProduct LIMIT 1")
    fun checkInsertName(nameProduct : String): LiveData<ShoppingItem>

    @Delete
    suspend fun delete(item: ShoppingItem)

    @Query("SELECT * FROM shopping_items")
    fun getAllShoppingItem(): LiveData<List<ShoppingItem>>

    @Query("SELECT * FROM shopping_items e where e.item_name = :nameProduct")
    fun getByNameProduct(nameProduct : String): LiveData<ShoppingItem>

    @Query("SELECT DISTINCT category FROM shopping_items")
    fun getCategories(): LiveData<List<String>>


}