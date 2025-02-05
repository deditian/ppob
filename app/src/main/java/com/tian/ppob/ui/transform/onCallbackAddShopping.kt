package com.tian.ppob.ui.transform

import com.tian.ppob.data.db.entities.ShoppingItem


interface onCallbackAddShopping {
    fun addShopping(product: ShoppingItem)
}