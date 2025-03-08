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


class TransFormAdapter (private val onItemClick: (ShoppingItem) -> Unit) : BaseAdapter<ShoppingItem, ItemTransformBinding>() {
    override fun createdBinding(parent: ViewGroup, viewType: Int) = ItemTransformBinding.inflate(
        LayoutInflater.from(parent.context), parent, false
    )

    override fun bind(binding: ItemTransformBinding, item: ShoppingItem) {
        item.let {
            binding.tvStock?.text = it.quantity.toString() + " pcs"
            binding.tvTitle?.text = it.name
            binding.tvPrice?.text = it.price.toInt().toRupiah()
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
        }

    }
}
