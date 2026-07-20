package com.tian.ppob.ui.transform

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.FragmentManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.tian.ppob.databinding.DialogReceiptBinding
import com.tian.ppob.databinding.ItemReceiptProductBinding
import com.tian.ppob.utils.toRupiah
import java.text.SimpleDateFormat
import java.util.*

class ReceiptBottomSheet : BottomSheetDialogFragment() {

    private var _binding: DialogReceiptBinding? = null
    private val binding get() = _binding!!

    private lateinit var orderData: OrderData

    companion object {
        fun show(fragmentManager: FragmentManager, data: OrderData) {
            ReceiptBottomSheet().apply {
                this.orderData = data
            }.show(fragmentManager, "ReceiptBottomSheet")
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = DialogReceiptBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupReceiptInfo()
        setupRecyclerView()

        binding.btnClose.setOnClickListener { 
            dismiss()
            if (activity is PaymentActivity) activity?.finish()
        }
        binding.btnDone.setOnClickListener { 
            dismiss()
            if (activity is PaymentActivity) activity?.finish()
        }
        binding.btnShare.setOnClickListener {
            // Logika bagikan struk bisa diimplementasikan di sini (misal: capture view to image)
        }
    }

    private fun setupReceiptInfo() {
        val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        binding.tvOrderDate.text = sdf.format(Date())
        binding.tvOrderId.text = "Order #TS-${System.currentTimeMillis().toString().takeLast(6)}"
        
        binding.tvCustomerPhone.text = orderData.customerPhone
        binding.tvTableNo.text = "Table ${orderData.tableNo}"
        
        binding.tvSubtotal.text = orderData.subtotal.toInt().toRupiah().replace("Rp ", "")
        binding.tvTax.text = orderData.tax.toInt().toRupiah().replace("Rp ", "")
        binding.tvPlatformFee.text = orderData.platformFee.toInt().toRupiah().replace("Rp ", "")
        binding.tvRounding.text = orderData.rounding.toInt().toRupiah().replace("Rp ", "")
        binding.tvTotal.text = orderData.total.toInt().toRupiah().replace("Rp ", "")
        
        binding.tvPaymentMethod.text = "Metode Pembayaran: ${orderData.orderType}"
        
        if (orderData.orderType.contains("Tunai", ignoreCase = true)) {
            binding.layoutCashDetails.visibility = View.VISIBLE
            binding.tvCashReceived.text = orderData.cashReceived.toInt().toRupiah().replace("Rp ", "")
            binding.tvChange.text = orderData.changeAmount.toInt().toRupiah().replace("Rp ", "")
        }
    }

    private fun setupRecyclerView() {
        binding.rvReceiptItems.adapter = ReceiptItemAdapter(orderData.items)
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

    inner class ReceiptItemAdapter(private val items: List<OrderItem>) : 
        RecyclerView.Adapter<ReceiptItemAdapter.ViewHolder>() {

        inner class ViewHolder(val binding: ItemReceiptProductBinding) : RecyclerView.ViewHolder(binding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val binding = ItemReceiptProductBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return ViewHolder(binding)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val item = items[position]
            holder.binding.tvItemName.text = item.name
            
            val totalItemPrice = item.qty * item.price
            holder.binding.tvItemTotal.text = totalItemPrice.toInt().toRupiah().replace("Rp ", "")
            
            holder.binding.tvItemDetail.text = "${item.qty} x ${item.price.toInt().toRupiah().replace("Rp ", "")}"
            
            if (item.note.isNotEmpty()) {
                holder.binding.tvItemNote.visibility = View.VISIBLE
                holder.binding.tvItemNote.text = "Note: ${item.note}"
            } else {
                holder.binding.tvItemNote.visibility = View.GONE
            }
        }

        override fun getItemCount() = items.size
    }
}
