package com.tian.ppob.ui.transform

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.switchMap
import androidx.lifecycle.viewModelScope
import com.tian.ppob.data.db.entities.OrderEntity
import com.tian.ppob.data.db.entities.OrderItemEntity
import com.tian.ppob.data.db.entities.ShoppingItem
import com.tian.ppob.data.repository.ShoppingRepository
import com.tian.ppob.model.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class TransformViewModel @Inject constructor(
    val repository: ShoppingRepository
):ViewModel() {

    private val _insert = MutableLiveData<ShoppingItem>()
    val insertResponse = _insert.switchMap { repository.upsert(it) }

    private val _allProduct = MutableLiveData<Unit>()
    val allProduct = _allProduct.switchMap { repository.getAllShoppingItem() }

    val categories = repository.getCategories()


    private val _orderCounts = MutableStateFlow<Map<Int, Int>>(emptyMap())
    val orderCounts: kotlinx.coroutines.flow.StateFlow<Map<Int, Int>> = _orderCounts

    private val _orderNotes = MutableStateFlow<Map<Int, String>>(emptyMap())
    val orderNotes: kotlinx.coroutines.flow.StateFlow<Map<Int, String>> = _orderNotes

    fun updateOrderCount(itemId: Int, count: Int) {
        val current = _orderCounts.value.toMutableMap()
        if (count > 0) current[itemId] = count else {
            current.remove(itemId)
            // Hapus juga catatan jika item dihapus dari pesanan
            val currentNotes = _orderNotes.value.toMutableMap()
            currentNotes.remove(itemId)
            _orderNotes.value = currentNotes
        }
        _orderCounts.value = current
    }

    fun updateOrderNote(itemId: Int, note: String) {
        val current = _orderNotes.value.toMutableMap()
        if (note.isNotEmpty()) current[itemId] = note else current.remove(itemId)
        _orderNotes.value = current
    }

    fun clearOrders() {
        _orderCounts.value = emptyMap()
        _orderNotes.value = emptyMap()
    }

    private val _checkName = MutableLiveData<String>()
    val checkName = _checkName.switchMap {  repository.checkInsertName(it) }

    fun checkName(name : String) = viewModelScope.launch {
        _checkName.value = name
    }


    fun insert(item: ShoppingItem) = viewModelScope.launch {
        _insert.value = item
    }





    fun getAllShoppingItem() = viewModelScope.launch {
        _allProduct.value = Unit
    }


    fun getByNameProduct(nameProduct:String) = repository.getByNameProduct(nameProduct)


    fun delete(item: ShoppingItem) = viewModelScope.launch {
        repository.delete(item)
    }

    fun saveOrder(order: OrderEntity, items: List<OrderItemEntity>) = viewModelScope.launch {
        repository.saveOrder(order, items)
    }

    val allOrders = repository.getAllOrders()
}
