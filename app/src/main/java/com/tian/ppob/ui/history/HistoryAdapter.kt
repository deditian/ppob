package com.tian.ppob.ui.history

import android.view.LayoutInflater
import android.view.ViewGroup
import com.tian.ppob.base.BaseAdapter
import com.tian.ppob.data.db.entities.OrderEntity
import com.tian.ppob.databinding.ItemHistoryBinding
import com.tian.ppob.utils.toRupiah
import java.text.SimpleDateFormat
import java.util.*

class HistoryAdapter(private val onItemClick: (OrderEntity) -> Unit) : 
    BaseAdapter<OrderEntity, ItemHistoryBinding>() {

    override fun createdBinding(parent: ViewGroup, viewType: Int) = 
        ItemHistoryBinding.inflate(LayoutInflater.from(parent.context), parent, false)

    override fun bind(binding: ItemHistoryBinding, item: OrderEntity) {
        binding.tvOrderId.text = "#${item.orderId.takeLast(10)}"
        
        val sdf = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
        binding.tvOrderTime.text = sdf.format(Date(item.date))
        
        binding.tvTotalPrice.text = item.total.toInt().toRupiah()
        binding.tvPaymentMethod.text = item.paymentMethod
        binding.tvTableNo.text = "Meja ${item.tableNo}"
        
        binding.root.setOnClickListener { onItemClick(item) }
    }
}
