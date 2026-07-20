package com.tian.ppob.ui.transform

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.FragmentManager
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.tian.ppob.databinding.DialogCashPaymentBinding
import com.tian.ppob.utils.toRupiah

class CashPaymentBottomSheet : BottomSheetDialogFragment() {

    private var _binding: DialogCashPaymentBinding? = null
    private val binding get() = _binding!!

    private var totalBill: Double = 0.0
    private var onComplete: ((Double, Double) -> Unit)? = null

    companion object {
        fun show(
            fragmentManager: FragmentManager,
            totalBill: Double,
            onComplete: (cashReceived: Double, changeAmount: Double) -> Unit
        ) {
            CashPaymentBottomSheet().apply {
                this.totalBill = totalBill
                this.onComplete = onComplete
            }.show(fragmentManager, "CashPaymentBottomSheet")
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = DialogCashPaymentBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.tvTotalBill.text = totalBill.toInt().toRupiah()
        binding.btnClose.setOnClickListener { dismiss() }

        setupInputWatcher()
        setupShortcuts()

        binding.btnCompleteCash.setOnClickListener {
            val cashReceived = binding.etCashReceived.text.toString().toDoubleOrNull() ?: 0.0
            if (cashReceived < totalBill) {
                binding.tilCashReceived.error = "Uang diterima kurang"
                return@setOnClickListener
            }
            val change = cashReceived - totalBill
            onComplete?.invoke(cashReceived, change)
            dismiss()
        }
    }

    private fun setupInputWatcher() {
        binding.etCashReceived.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                calculateChange()
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun calculateChange() {
        val input = binding.etCashReceived.text.toString().toDoubleOrNull() ?: 0.0
        val change = if (input >= totalBill) input - totalBill else 0.0
        binding.tvChangeAmount.text = change.toInt().toRupiah()
        binding.tilCashReceived.error = null
    }

    private fun setupShortcuts() {
        binding.chipExact.setOnClickListener {
            binding.etCashReceived.setText(totalBill.toInt().toString())
        }
        binding.chip50k.setOnClickListener {
            binding.etCashReceived.setText("50000")
        }
        binding.chip100k.setOnClickListener {
            binding.etCashReceived.setText("100000")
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
