package com.tian.ppob.data.repository

import com.tian.ppob.data.db.ShoppingDao
import com.tian.ppob.data.db.entities.ShoppingItem
import javax.inject.Inject


class ShoppingRepository @Inject constructor(
    private val shoppingDao : ShoppingDao
) {

    suspend fun upsert(item: ShoppingItem) = shoppingDao.upsert(item)

    suspend fun delete(item: ShoppingItem) = shoppingDao.delete(item)

    fun getAllShoppingItem() = shoppingDao.getAllShoppingItem()

    fun getByNameProduct(nameProduct: String) = shoppingDao.getByNameProduct(nameProduct)

}