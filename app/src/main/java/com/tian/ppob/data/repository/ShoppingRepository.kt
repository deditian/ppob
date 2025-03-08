package com.tian.ppob.data.repository

import com.tian.ppob.data.db.ShoppingDao
import com.tian.ppob.data.db.entities.ShoppingItem
import com.tian.ppob.model.Resource
import com.tian.ppob.model.dataResource
import javax.inject.Inject


class ShoppingRepository @Inject constructor(
    private val shoppingDao : ShoppingDao
) {

    suspend fun upsert(item: ShoppingItem) : Resource<Unit> {
       return dataResource {
           shoppingDao.upsert(item)
       }
    }


    suspend fun checkInsertName(nameProduct: String) : ShoppingItem {
        return   shoppingDao.checkInsertName(nameProduct)
    }

    suspend fun delete(item: ShoppingItem) = shoppingDao.delete(item)

    fun getAllShoppingItem() = shoppingDao.getAllShoppingItem()

    fun getByNameProduct(nameProduct: String) : Resource<String> {
        return dataResource {  shoppingDao.getByNameProduct(nameProduct)
        nameProduct
        }
    }

}