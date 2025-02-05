package com.tian.ppob.model

data class Product(
    val name: String,
    val qty:Double,
    val price:Double,
    val image:String, //base64
    val description:String
)
