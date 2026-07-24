package com.tian.ppob.ui.transform

import android.os.Bundle
import android.os.Parcelable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.FragmentManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.tian.ppob.data.db.entities.ShoppingItem
import com.tian.ppob.databinding.DialogCheckoutBinding
import com.tian.ppob.databinding.ItemCheckoutNoteBinding
import com.tian.ppob.utils.ImageHelper
import com.tian.ppob.utils.toRupiah
import kotlinx.parcelize.Parcelize

class CheckoutBottomSheet : BottomSheetDialogFragment() {

    private var _binding: DialogCheckoutBinding? = null
    private val binding get() = _binding!!

    private var selectedItems: List<Pair<ShoppingItem, Int>> = emptyList()
    private val itemNotes = mutableMapOf<Int, String>()

    companion object {
        fun show(
            fragmentManager: FragmentManager,
            items: List<Pair<ShoppingItem, Int>>,
            initialNotes: Map<Int, String> = emptyMap(),
            onProcess: (List<OrderItem>, String, String, Double, Double, Double, Double, Double) -> Unit
        ) {
            CheckoutBottomSheet().apply {
                this.selectedItems = items
                this.itemNotes.putAll(initialNotes)
                this.onProcessCallback = onProcess
            }.show(fragmentManager, "CheckoutBottomSheet")
        }
    }

    private var onProcessCallback: ((List<OrderItem>, String, String, Double, Double, Double, Double, Double) -> Unit)? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = DialogCheckoutBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        calculateTotal()

        binding.btnClose.setOnClickListener { dismiss() }

        binding.rgType.setOnCheckedChangeListener { _, checkedId ->
            val isDineIn = checkedId == binding.rbDineIn.id
            binding.tvLabelTableInfo.visibility = if (isDineIn) View.VISIBLE else View.GONE
            binding.tilTable.visibility = if (isDineIn) View.VISIBLE else View.GONE
        }

        binding.btnProcessOrder.setOnClickListener {
            val tableNo = binding.etTable.text.toString()
            if (binding.rbDineIn.isChecked && tableNo.isEmpty()) {
                binding.tilTable.error = "Meja wajib diisi untuk Dine In"
                return@setOnClickListener
            }
            
            val (finalItems, orderType, sub, tax, fee, round, total) = prepareOrderData()

            onProcessCallback?.invoke(finalItems, orderType, tableNo, sub, tax, fee, round, total)
            dismiss()
        }
    }

    private fun prepareOrderData(): OrderContext {
        val orderType = if (binding.rbDineIn.isChecked) "Dine In" else "Take Away"

        val finalItems = selectedItems.map { (item, qty) ->
            val note = itemNotes[item.id] ?: ""
            OrderItem(item.name, qty, item.price, note)
        }

        var subtotal = 0.0
        selectedItems.forEach { (item, qty) -> subtotal += item.price * qty }
        val tax = subtotal * 0.10
        val platformFee = 1000.0
        val totalBeforeRounding = subtotal + tax + platformFee
        val totalAfterRounding = kotlin.math.ceil(totalBeforeRounding / 100.0) * 100.0
        val roundingAmount = totalAfterRounding - totalBeforeRounding

        return OrderContext(finalItems, orderType, subtotal, tax, platformFee, roundingAmount, totalAfterRounding)
    }

    data class OrderContext(
        val items: List<OrderItem>,
        val type: String,
        val subtotal: Double,
        val tax: Double,
        val platformFee: Double,
        val rounding: Double,
        val total: Double
    )

    private fun calculateTotal() {
        var subtotal = 0.0
        selectedItems.forEach { (item, qty) ->
            subtotal += item.price * qty
        }

        val tax = subtotal * 0.10 // PPN 10%
        val platformFee = 1000.0
        
        val totalBeforeRounding = subtotal + tax + platformFee
        
        // Rounding up ke kelipatan 100 terdekat
        val totalAfterRounding = kotlin.math.ceil(totalBeforeRounding / 100.0) * 100.0
        val roundingAmount = totalAfterRounding - totalBeforeRounding

        binding.tvSubtotal.text = subtotal.toInt().toRupiah()
        binding.tvTax.text = tax.toInt().toRupiah()
        binding.tvPlatformFee.text = platformFee.toInt().toRupiah()
        binding.tvRounding.text = roundingAmount.toInt().toRupiah()
        binding.tvTotalPrice.text = totalAfterRounding.toInt().toRupiah()
    }

    private fun setupRecyclerView() {
        val adapter = CheckoutItemAdapter(selectedItems) { itemId, note ->
            itemNotes[itemId] = note
        }
        binding.rvCheckoutItems.apply {
            this.adapter = adapter
            layoutManager = LinearLayoutManager(context)
        }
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

    inner class CheckoutItemAdapter(
        private val items: List<Pair<ShoppingItem, Int>>,
        private val onNoteChanged: (Int, String) -> Unit
    ) : RecyclerView.Adapter<CheckoutItemAdapter.ViewHolder>() {

        inner class ViewHolder(val binding: ItemCheckoutNoteBinding) : RecyclerView.ViewHolder(binding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val binding = ItemCheckoutNoteBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return ViewHolder(binding)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val (item, qty) = items[position]
            holder.binding.tvTitle.text = item.name
            holder.binding.tvPrice.text = item.price.toInt().toRupiah()
            holder.binding.tvItemQty.text = qty.toString()
            
            val itemTotal = item.price * qty
            holder.binding.tvItemTotalPrice.text = itemTotal.toInt().toRupiah()
            
            val bitmap = ImageHelper.decodeImage(item.image)
            if (bitmap != null) {
                holder.binding.imgPictureProduct.visibility = View.VISIBLE
                holder.binding.tvImagePlaceholder.visibility = View.GONE
                holder.binding.imgPictureProduct.setImageBitmap(bitmap)
            } else {
                holder.binding.imgPictureProduct.visibility = View.GONE
                holder.binding.tvImagePlaceholder.visibility = View.VISIBLE
                
                val firstLetter = if (item.name.isNotEmpty()) item.name.take(1).uppercase() else "?"
                holder.binding.tvImagePlaceholder.text = firstLetter
                
                val colors = listOf("#F44336", "#E91E63", "#9C27B0", "#673AB7", "#3F51B5", "#2196F3", "#03A9F4", "#00BCD4", "#009688", "#4CAF50", "#8BC34A", "#CDDC39", "#FFEB3B", "#FFC107", "#FF9800", "#FF5722")
                val colorIndex = Math.abs(item.name.hashCode()) % colors.size
                holder.binding.tvImagePlaceholder.backgroundTintList = android.content.res.ColorStateList.valueOf(
                    android.graphics.Color.parseColor(colors[colorIndex])
                )
            }

            // Pre-fill note if exists
            holder.binding.etItemNote.setText(itemNotes[item.id] ?: "")
            
            holder.binding.etItemNote.setOnFocusChangeListener { _, hasFocus ->
                if (!hasFocus) {
                    onNoteChanged(item.id ?: -1, holder.binding.etItemNote.text.toString())
                }
            }
        }

        override fun getItemCount() = items.size
    }
}

@Parcelize
data class OrderData(
    val customerPhone: String,
    val customerEmail: String,
    val tableNo: String,
    val orderType: String,
    val items: List<OrderItem>,
    val subtotal: Double,
    val tax: Double,
    val platformFee: Double,
    val rounding: Double,
    val total: Double,
    val cashReceived: Double = 0.0,
    val changeAmount: Double = 0.0
) : Parcelable

@Parcelize
data class OrderItem(
    val name: String,
    val qty: Int,
    val price: Double,
    val note: String
) : Parcelable
