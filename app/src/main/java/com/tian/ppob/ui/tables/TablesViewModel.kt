package com.tian.ppob.ui.tables

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tian.ppob.data.db.entities.TableEntity
import com.tian.ppob.data.repository.ShoppingRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TablesViewModel @Inject constructor(
    private val repository: ShoppingRepository
) : ViewModel() {

    val allTables = repository.getAllTables()

    fun initDefaultTables() = viewModelScope.launch {
        // Create 20 tables if none exist
        val currentTables = repository.getAllTables().value
        if (currentTables.isNullOrEmpty()) {
            val defaultTables = (1..20).map { 
                TableEntity(it, it.toString())
            }
            repository.insertTables(defaultTables)
        }
    }

    fun updateTableStatus(tableNumber: String, status: String, orderId: String? = null) = viewModelScope.launch {
        val table = repository.getTableByNumber(tableNumber)
        table?.let {
            it.status = status
            it.currentOrderId = orderId
            repository.updateTable(it)
        }
    }
}
