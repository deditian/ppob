package com.tian.ppob.ui.transform

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.tian.ppob.data.db.entities.ShoppingItem
import com.tian.ppob.data.repository.ShoppingRepository
import com.tian.ppob.model.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class TransformViewModel @Inject constructor(
    private val repository: ShoppingRepository
):ViewModel() {

    private val _insert = MutableStateFlow<Resource<ShoppingItem?>>(Resource.Success(null))
    val insertResponse = _insert.asLiveData()

    fun insert(item: ShoppingItem) = viewModelScope.launch {
        _insert.value = Resource.Loading
        val result = repository.upsert(item)
        if (result is Resource.Success) {
            val checkResult = repository.checkInsertName(item.name)
            _insert.value = Resource.Success(checkResult)
            reset()
        } else {
            _insert.value = Resource.Error("gk ada")
        }
    }


    fun delete(item: ShoppingItem) = CoroutineScope(Dispatchers.IO).launch {
        repository.delete(item)
    }
    fun getAllShoppingItem() = repository.getAllShoppingItem()


    fun getByNameProduct(nameProduct:String) = repository.getByNameProduct(nameProduct)



    private fun reset(){
        _insert.value = Resource.Success(null)
    }
}