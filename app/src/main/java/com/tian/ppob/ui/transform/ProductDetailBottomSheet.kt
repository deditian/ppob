package com.tian.ppob.ui.transform

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.FragmentManager
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.tian.ppob.data.db.entities.ShoppingItem
import com.tian.ppob.databinding.DialogProductDetailBinding
import com.tian.ppob.utils.ImageHelper
import com.tian.ppob.utils.toRupiah

class ProductDetailBottomSheet : BottomSheetDialogFragment() {

    private var _binding: DialogProductDetailBinding? = null
    private val binding get() = _binding!!

    private lateinit var item: ShoppingItem
    private var initialCount: Int = 0
    private var currentCount: Int = 1
    
    private var onAddOrderCallback: ((ShoppingItem, Int, String) -> Unit)? = null

    companion object {
        fun show(
            fragmentManager: FragmentManager,
            item: ShoppingItem,
            currentCount: Int,
            onAddOrder: (ShoppingItem, Int, String) -> Unit
        ) {
            ProductDetailBottomSheet().apply {
                this.item = item
                this.initialCount = currentCount
                this.currentCount = if (currentCount > 0) currentCount else 1
                this.onAddOrderCallback = onAddOrder
            }.show(fragmentManager, "ProductDetailBottomSheet")
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = DialogProductDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupUI()
        updateTotalButton()

        binding.btnClose.setOnClickListener { dismiss() }

        binding.btnPlus.setOnClickListener {
            currentCount++
            updateQuantityUI()
        }

        binding.btnMinus.setOnClickListener {
            if (currentCount > 1) {
                currentCount--
                updateQuantityUI()
            }
        }

        binding.btnAddOrder.setOnClickListener {
            val note = binding.etNote.text.toString()
            onAddOrderCallback?.invoke(item, currentCount, note)
            dismiss()
        }
    }

    private fun setupUI() {
        binding.tvTitle.text = item.name
        binding.tvPrice.text = item.price.toInt().toRupiah()
        binding.tvDescription.text = item.description
        
        val bitmap = ImageHelper.decodeImage(item.image)
        if (bitmap != null) {
            binding.imgProduct.visibility = View.VISIBLE
            binding.tvImagePlaceholder.visibility = View.GONE
            binding.imgProduct.setImageBitmap(bitmap)
        } else {
            binding.imgProduct.visibility = View.GONE
            binding.tvImagePlaceholder.visibility = View.VISIBLE
            
            val firstLetter = if (item.name.isNotEmpty()) item.name.take(1).uppercase() else "?"
            binding.tvImagePlaceholder.text = firstLetter
            
            val colors = listOf("#F44336", "#E91E63", "#9C27B0", "#673AB7", "#3F51B5", "#2196F3", "#03A9F4", "#00BCD4", "#009688", "#4CAF50", "#8BC34A", "#CDDC39", "#FFEB3B", "#FFC107", "#FF9800", "#FF5722")
            val colorIndex = Math.abs(item.name.hashCode()) % colors.size
            binding.tvImagePlaceholder.setBackgroundColor(android.graphics.Color.parseColor(colors[colorIndex]))
        }
        
        updateQuantityUI()
    }

    private fun updateQuantityUI() {
        binding.tvQuantity.text = currentCount.toString()
        updateTotalButton()
    }

    private fun updateTotalButton() {
        val total = item.price * currentCount
        binding.btnAddOrder.text = "Tambah Pesanan - ${total.toInt().toRupiah()}"
    }

    override fun onStart() {
        super.onStart()
        dialog?.let { dialog ->
            val bottomSheet = dialog.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)
            bottomSheet?.layoutParams?.height = ViewGroup.LayoutParams.MATCH_PARENT
            val behavior = BottomSheetBehavior.from(bottomSheet!!)
            behavior.state = BottomSheetBehavior.STATE_EXPANDED
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
