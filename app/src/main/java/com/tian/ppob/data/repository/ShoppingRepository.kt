package com.tian.ppob.data.repository

import android.content.res.loader.ResourcesLoader
import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import com.tian.ppob.data.db.ShoppingDao
import com.tian.ppob.data.db.entities.OrderEntity
import com.tian.ppob.data.db.entities.OrderItemEntity
import com.tian.ppob.data.db.entities.ShoppingItem
import com.tian.ppob.data.db.entities.TableEntity
import com.tian.ppob.model.Resource
import com.tian.ppob.model.dataResource
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.apache.commons.collections4.ListValuedMap
import javax.inject.Inject


class ShoppingRepository @Inject constructor(
    private val shoppingDao : ShoppingDao
) {

     fun upsert(item: ShoppingItem) : LiveData<Resource<ShoppingItem>> {
         val data = MediatorLiveData<Resource<ShoppingItem>>()
         data.value = Resource.Loading

         CoroutineScope(Dispatchers.IO).launch {
             try {
                 shoppingDao.upsert(item)
                 launch(Dispatchers.Main) { data.postValue(Resource.Success(item))}
             } catch (e: Exception) {
                 data.postValue(Resource.Error(e.message ?: "Error inserting item"))
             }
         }

         return data
    }

    suspend fun insertAll(items: List<ShoppingItem>) = shoppingDao.insertAll(items)

    fun checkInsertName(nameProduct: String) : LiveData<Resource<ShoppingItem>> {
        val data = MediatorLiveData<Resource<ShoppingItem>>()
        data.value = Resource.Loading
        val source =  shoppingDao.checkInsertName(nameProduct)
        data.addSource(source) {
            data.value = Resource.Success(it)
        }
        return  data
    }

    suspend fun delete(item: ShoppingItem) = shoppingDao.delete(item)

    fun getAllShoppingItem() : LiveData<Resource<List<ShoppingItem>>> {
        val data = MediatorLiveData<Resource<List<ShoppingItem>>>()
        data.value = Resource.Loading
        val source = shoppingDao.getAllShoppingItem()
        data.addSource(source) { shoppingItems ->
            data.value = Resource.Success(shoppingItems)
        }
        return  data
    }

    fun getByNameProduct(nameProduct: String) : Resource<String> {
        return dataResource {  shoppingDao.getByNameProduct(nameProduct)
        nameProduct
        }
    }

    fun getCategories() = shoppingDao.getCategories()

    suspend fun saveOrder(order: OrderEntity, items: List<OrderItemEntity>) {
        shoppingDao.insertOrder(order)
        shoppingDao.insertOrderItems(items)
        // Kurangi stok setiap item
        items.forEach { item ->
            shoppingDao.reduceStock(item.name, item.qty)
        }
    }

    fun getAllOrders() = shoppingDao.getAllOrders()

    suspend fun getOrderItems(orderId: String) = shoppingDao.getItemsByOrderId(orderId)

    fun getTopProducts() = shoppingDao.getTopProducts()
    
    fun getPaymentStats() = shoppingDao.getPaymentStats()

    fun getAllTables() = shoppingDao.getAllTables()

    suspend fun getTablesCount() = shoppingDao.getTablesCount()

    suspend fun insertTables(tables: List<TableEntity>) = shoppingDao.insertTables(tables)

    suspend fun updateTable(table: TableEntity) = shoppingDao.updateTable(table)

    suspend fun getTableByNumber(number: String) = shoppingDao.getTableByNumber(number)

    fun getDailyRevenue(since: Long) = shoppingDao.getDailyRevenue(since)
}

