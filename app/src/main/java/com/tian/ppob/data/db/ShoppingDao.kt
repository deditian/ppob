package com.tian.ppob.data.db

import androidx.lifecycle.LiveData
import androidx.room.*
import com.tian.ppob.data.db.entities.OrderEntity
import com.tian.ppob.data.db.entities.OrderItemEntity
import com.tian.ppob.data.db.entities.ShoppingItem
import com.tian.ppob.data.db.entities.TableEntity
import com.tian.ppob.model.Product
import com.tian.ppob.model.Resource


@Dao
interface ShoppingDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: ShoppingItem)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<ShoppingItem>)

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

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: OrderEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrderItems(items: List<OrderItemEntity>)

    @Query("SELECT * FROM orders ORDER BY date DESC")
    fun getAllOrders(): LiveData<List<OrderEntity>>

    @Query("SELECT * FROM order_items WHERE parentOrderId = :orderId")
    suspend fun getItemsByOrderId(orderId: String): List<OrderItemEntity>

    @Query("SELECT name, SUM(qty) as totalQty FROM order_items GROUP BY name ORDER BY totalQty DESC LIMIT 5")
    fun getTopProducts(): LiveData<List<TopProduct>>

    @Query("SELECT paymentMethod, COUNT(*) as count FROM orders GROUP BY paymentMethod")
    fun getPaymentStats(): LiveData<List<PaymentStat>>

    // TABLE QUERIES
    @Query("SELECT * FROM tables ORDER BY tableId ASC")
    fun getAllTables(): LiveData<List<TableEntity>>

    @Query("SELECT COUNT(*) FROM tables")
    suspend fun getTablesCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTables(tables: List<TableEntity>)

    @Update
    suspend fun updateTable(table: TableEntity)

    @Query("SELECT * FROM tables WHERE tableNumber = :number LIMIT 1")
    suspend fun getTableByNumber(number: String): TableEntity?

    @Query("SELECT (date / 86400000) * 86400000 as day, SUM(total) as revenue FROM orders WHERE date >= :since GROUP BY day ORDER BY day ASC")
    fun getDailyRevenue(since: Long): LiveData<List<DailyRevenue>>

    @Query("UPDATE shopping_items SET item_quantity = item_quantity - :qty WHERE item_name = :name")
    suspend fun reduceStock(name: String, qty: Int)
}

data class TopProduct(val name: String, val totalQty: Int)
data class PaymentStat(val paymentMethod: String, val count: Int)
data class DailyRevenue(val day: Long, val revenue: Double)
