package com.tian.ppob.ui.transform

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.switchMap
import androidx.lifecycle.viewModelScope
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
    private val repository: ShoppingRepository
):ViewModel() {

    private val _insert = MutableLiveData<ShoppingItem>()
    val insertResponse = _insert.switchMap { repository.upsert(it) }

    private val _allProduct = MutableLiveData<Unit>()
    val allProduct = _allProduct.switchMap { repository.getAllShoppingItem() }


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
}