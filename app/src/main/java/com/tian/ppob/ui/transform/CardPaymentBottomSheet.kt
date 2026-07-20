package com.tian.ppob.ui.transform

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.FragmentManager
import androidx.lifecycle.lifecycleScope
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.tian.ppob.databinding.DialogCardPaymentBinding
import com.tian.ppob.utils.toRupiah
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class CardPaymentBottomSheet : BottomSheetDialogFragment() {

    private var _binding: DialogCardPaymentBinding? = null
    private val binding get() = _binding!!

    private var totalAmount: Double = 0.0
    private var onPaymentSuccess: (() -> Unit)? = null

    companion object {
        fun show(
            fragmentManager: FragmentManager,
            totalAmount: Double,
            onSuccess: () -> Unit
        ) {
            CardPaymentBottomSheet().apply {
                this.totalAmount = totalAmount
                this.onPaymentSuccess = onSuccess
            }.show(fragmentManager, "CardPaymentBottomSheet")
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = DialogCardPaymentBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.tvTotalPrice.text = totalAmount.toInt().toRupiah()
        binding.btnClose.setOnClickListener { dismiss() }
        
        binding.btnSimulateRead.setOnClickListener {
            simulateCardReading()
        }
    }

    private fun simulateCardReading() {
        binding.btnSimulateRead.isEnabled = false
        binding.btnSimulateRead.text = "Membaca Kartu..."
        
        viewLifecycleOwner.lifecycleScope.launch {
            delay(2000) // 2 Seconds simulation
            Toast.makeText(context, "Pembayaran Berhasil!", Toast.LENGTH_SHORT).show()
            onPaymentSuccess?.invoke()
            dismiss()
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
}
