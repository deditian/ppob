package com.tian.ppob.ui.transform

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.FragmentManager
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.tian.ppob.databinding.DialogPaymentBinding
import com.tian.ppob.utils.toRupiah

class PaymentBottomSheet : BottomSheetDialogFragment() {

    private var _binding: DialogPaymentBinding? = null
    private val binding get() = _binding!!

    private var items: List<OrderItem> = emptyList()
    private var orderType: String = ""
    private var subtotal: Double = 0.0
    private var tax: Double = 0.0
    private var platformFee: Double = 0.0
    private var rounding: Double = 0.0
    private var total: Double = 0.0

    private var onCompleteCallback: ((OrderData) -> Unit)? = null

    companion object {
        fun show(
            fragmentManager: FragmentManager,
            items: List<OrderItem>,
            orderType: String,
            subtotal: Double,
            tax: Double,
            platformFee: Double,
            rounding: Double,
            total: Double,
            onComplete: (OrderData) -> Unit
        ) {
            PaymentBottomSheet().apply {
                this.items = items
                this.orderType = orderType
                this.subtotal = subtotal
                this.tax = tax
                this.platformFee = platformFee
                this.rounding = rounding
                this.total = total
                this.onCompleteCallback = onComplete
            }.show(fragmentManager, "PaymentBottomSheet")
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = DialogPaymentBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.tvTotalPrice.text = total.toInt().toRupiah()
        binding.btnBack.setOnClickListener { dismiss() }

        setupPaymentSelection()

        binding.btnPay.setOnClickListener {
            val phone = binding.etPhone.text.toString()
            val email = binding.etEmail.text.toString()
            val tableNo = binding.etTable.text.toString()

            if (phone.isEmpty()) {
                binding.tilPhone.error = "Nomor telepon tidak boleh kosong"
                return@setOnClickListener
            }
            if (tableNo.isEmpty()) {
                binding.tilTable.error = "Nomor meja tidak boleh kosong"
                return@setOnClickListener
            }
            if (!binding.cbTerms.isChecked) {
                Toast.makeText(requireContext(), "Harap setujui syarat dan ketentuan", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (binding.rbCash.isChecked) {
                // Jika Tunai, buka halaman Cash Payment
                CashPaymentBottomSheet.show(parentFragmentManager, total) { cashReceived, change ->
                    val orderData = createOrderData(phone, email, tableNo, "Tunai", cashReceived, change)
                    onCompleteCallback?.invoke(orderData)
                    dismiss()
                }
            } else if (binding.rbQris.isChecked) {
                // Jika QRIS, buka halaman QRIS Payment
                QrisPaymentBottomSheet.show(parentFragmentManager, total) {
                    val orderData = createOrderData(phone, email, tableNo, "QRIS", 0.0, 0.0)
                    onCompleteCallback?.invoke(orderData)
                    dismiss()
                }
            } else {
                // Jika Card, langsung proses
                val orderData = createOrderData(phone, email, tableNo, "Card", 0.0, 0.0)
                onCompleteCallback?.invoke(orderData)
                dismiss()
            }
        }
    }

    private fun createOrderData(
        phone: String, 
        email: String, 
        tableNo: String, 
        method: String,
        cashReceived: Double,
        change: Double
    ): OrderData {
        return OrderData(
            customerPhone = phone,
            customerEmail = email,
            tableNo = tableNo,
            orderType = method,
            items = items,
            subtotal = subtotal,
            tax = tax,
            platformFee = platformFee,
            rounding = rounding,
            total = total,
            cashReceived = cashReceived,
            changeAmount = change
        )
    }

    private fun setupPaymentSelection() {
        binding.cardQris.setOnClickListener { selectPaymentMethod("QRIS") }
        binding.cardCard.setOnClickListener { selectPaymentMethod("CARD") }
        binding.cardCash.setOnClickListener { selectPaymentMethod("CASH") }
    }

    private fun selectPaymentMethod(method: String) {
        binding.rbQris.isChecked = method == "QRIS"
        binding.rbCard.isChecked = method == "CARD"
        binding.rbCash.isChecked = method == "CASH"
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
