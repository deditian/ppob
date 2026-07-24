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


import android.view.View
import com.tian.ppob.databinding.ItemCategoryHeaderBinding

sealed class TransformListItem {
    data class Header(val categoryName: String) : TransformListItem()
    data class Item(val item: ShoppingItem) : TransformListItem()
}

class TransFormAdapter (
    private val onItemClick: (ShoppingItem) -> Unit,
    private val onPlusClick: (ShoppingItem, Int) -> Unit,
    private val onMinusClick: (ShoppingItem, Int) -> Unit
) : androidx.recyclerview.widget.RecyclerView.Adapter<TransFormAdapter.TransformViewHolder>() {

    private var originalItems = listOf<TransformListItem>()
    private var items = listOf<TransformListItem>()
    private var orderCounts = mutableMapOf<Int, Int>()

    fun submitList(newList: List<TransformListItem>) {
        this.originalItems = newList
        this.items = newList
        notifyDataSetChanged()
    }

    fun filter(query: String): Boolean {
        if (query.isEmpty()) {
            items = originalItems
        } else {
            val lowerCaseQuery = query.lowercase()
            val filtered = mutableListOf<TransformListItem>()
            var lastHeader: TransformListItem.Header? = null
            
            originalItems.forEach { listItem ->
                when (listItem) {
                    is TransformListItem.Header -> {
                        lastHeader = listItem
                    }
                    is TransformListItem.Item -> {
                        if (listItem.item.name.lowercase().contains(lowerCaseQuery)) {
                            lastHeader?.let {
                                if (!filtered.contains(it)) {
                                    filtered.add(it)
                                }
                            }
                            filtered.add(listItem)
                        }
                    }
                }
            }
            items = filtered
        }
        notifyDataSetChanged()
        return items.isNotEmpty()
    }

    fun setOrderCounts(counts: Map<Int, Int>) {
        this.orderCounts = counts.toMutableMap()
        notifyDataSetChanged()
    }

    override fun getItemViewType(position: Int): Int {
        return when (items[position]) {
            is TransformListItem.Header -> 0
            is TransformListItem.Item -> 1
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TransformViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return if (viewType == 0) {
            HeaderViewHolder(ItemCategoryHeaderBinding.inflate(inflater, parent, false))
        } else {
            ItemViewHolder(ItemTransformBinding.inflate(inflater, parent, false))
        }
    }

    override fun onBindViewHolder(holder: TransformViewHolder, position: Int) {
        when (val item = items[position]) {
            is TransformListItem.Header -> (holder as HeaderViewHolder).bind(item)
            is TransformListItem.Item -> (holder as ItemViewHolder).bind(item.item)
        }
    }

    override fun getItemCount() = items.size

    fun getPositionOfCategory(category: String): Int {
        return items.indexOfFirst { it is TransformListItem.Header && it.categoryName == category }
    }
    
    fun getCategoryAtPosition(position: Int): String? {
        for (i in position downTo 0) {
            if (items[i] is TransformListItem.Header) {
                return (items[i] as TransformListItem.Header).categoryName
            }
        }
        return null
    }

    abstract class TransformViewHolder(view: View) : androidx.recyclerview.widget.RecyclerView.ViewHolder(view)

    inner class HeaderViewHolder(private val binding: ItemCategoryHeaderBinding) : TransformViewHolder(binding.root) {
        fun bind(header: TransformListItem.Header) {
            binding.tvCategoryTitle.text = header.categoryName.lowercase().replaceFirstChar { it.uppercase() }
        }
    }

    inner class ItemViewHolder(private val binding: ItemTransformBinding) : TransformViewHolder(binding.root) {
        private val placeholderColors = listOf(
            "#F44336", "#E91E63", "#9C27B0", "#673AB7", "#3F51B5",
            "#2196F3", "#03A9F4", "#00BCD4", "#009688", "#4CAF50",
            "#8BC34A", "#CDDC39", "#FFEB3B", "#FFC107", "#FF9800", "#FF5722"
        )

        fun bind(item: ShoppingItem) {
            binding.tvStock?.text = "${item.quantity} pcs"
            val currentOrder = orderCounts[item.id] ?: 0
            binding.tvCount?.text = currentOrder.toString()
            binding.tvTitle?.text = item.name
            binding.tvPrice?.text = item.price.toInt().toRupiah()
            
            val bitmap = ImageHelper.decodeImage(item.image)
            if (bitmap != null) {
                binding.imgPictureProduct?.visibility = View.VISIBLE
                binding.tvImagePlaceholder?.visibility = View.GONE
                binding.imgPictureProduct?.setImageBitmap(bitmap)
            } else {
                binding.imgPictureProduct?.visibility = View.GONE
                binding.tvImagePlaceholder?.visibility = View.VISIBLE
                
                // Set First Letter
                val firstLetter = if (item.name.isNotEmpty()) item.name.take(1).uppercase() else "?"
                binding.tvImagePlaceholder?.text = firstLetter
                
                // Set Random/Consistent Background Color
                val colorIndex = Math.abs(item.name.hashCode()) % placeholderColors.size
                binding.tvImagePlaceholder?.backgroundTintList = android.content.res.ColorStateList.valueOf(
                    android.graphics.Color.parseColor(placeholderColors[colorIndex])
                )
            }
            
            binding.imgStockIcon?.setColorFilter(
                ContextCompat.getColor(binding.root.context,
                    when {
                        item.quantity == 0 -> R.color.error_active
                        item.quantity < 50 -> R.color.warning
                        else -> R.color.success_active
                    }
                )
            )

            binding.root.setOnClickListener { onItemClick(item) }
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
}
