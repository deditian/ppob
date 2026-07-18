package com.tian.ppob.ui.transform

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import com.tian.ppob.R
import com.tian.ppob.base.BaseAdapter
import com.tian.ppob.data.db.entities.ShoppingItem
import com.tian.ppob.databinding.ItemTransformBinding
import com.tian.ppob.utils.ImageHelper
import com.tian.ppob.utils.toRupiah


class TransFormAdapter (
    private val onItemClick: (ShoppingItem) -> Unit,
    private val onPlusClick: (ShoppingItem, Int) -> Unit,
    private val onMinusClick: (ShoppingItem, Int) -> Unit
) : BaseAdapter<ShoppingItem, ItemTransformBinding>() {

    private var orderCounts = mutableMapOf<Int, Int>()

    fun setOrderCounts(counts: Map<Int, Int>) {
        this.orderCounts = counts.toMutableMap()
        notifyDataSetChanged()
    }

    fun getTotalOrderCount(): Int = orderCounts.values.sum()

    fun getSelectedItems(): List<Pair<ShoppingItem, Int>> {
        return currentList.filter { (orderCounts[it.id] ?: 0) > 0 }
            .map { it to (orderCounts[it.id] ?: 0) }
    }

    fun clearOrders() {
        orderCounts.clear()
        notifyDataSetChanged()
    }

    override fun createdBinding(parent: ViewGroup, viewType: Int) = ItemTransformBinding.inflate(
        LayoutInflater.from(parent.context), parent, false
    )

    override fun bind(binding: ItemTransformBinding, item: ShoppingItem) {
        // Menampilkan stok asli dari database
        binding.tvStock?.text = "${item.quantity} pcs"
        
        // Menampilkan jumlah pesanan (mulai dari 0)
        val currentOrder = orderCounts[item.id] ?: 0
        binding.tvCount?.text = currentOrder.toString()

        binding.tvTitle?.text = item.name
        binding.tvPrice?.text = item.price.toInt().toRupiah()
        val bitmap = ImageHelper.decodeImage(item.image)
        binding.imgPictureProduct?.setImageBitmap(bitmap)
        
        binding.imgStockIcon?.setColorFilter(
            ContextCompat.getColor(
                binding.root.context,
                when {
                    item.quantity == 0 -> R.color.error_active
                    item.quantity < 50 -> R.color.warning
                    else -> R.color.success_active
                }
            )
        )

        binding.root.setOnClickListener {
            onItemClick(item)
        }

        binding.btnPlus?.setOnClickListener {
            val itemId = item.id ?: -1
            val newCount = (orderCounts[itemId] ?: 0) + 1
            orderCounts[itemId] = newCount
            binding.tvCount?.text = newCount.toString()
            onPlusClick(item, newCount)
        }

        binding.btnMinus?.setOnClickListener {
            val itemId = item.id ?: -1
            val current = orderCounts[itemId] ?: 0
            if (current > 0) {
                val newCount = current - 1
                orderCounts[itemId] = newCount
                binding.tvCount?.text = newCount.toString()
                onMinusClick(item, newCount)
            }
        }
    }
}
