package com.tian.ppob.model

sealed class Resource<out R> {
    data class Success<out T>(val data: T) : Resource<T>()
    data class Error(val message: String, val throwable: Throwable? = null) : Resource<Nothing>()
    object Loading : Resource<Nothing>()
}

inline fun <T> dataResource(action: () -> T): Resource<T> {
    return try {
        Resource.Loading
        Resource.Success(action())
    } catch (e: Exception) {
        Resource.Error("Gagal menyimpan data", e)
    }
}