package com.tian.ppob.ui.transform

import android.os.Bundle
import android.os.CountDownTimer
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.FragmentManager
import androidx.lifecycle.lifecycleScope
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.tian.ppob.databinding.DialogQrisPaymentBinding
import com.tian.ppob.utils.toRupiah
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class QrisPaymentBottomSheet : BottomSheetDialogFragment() {

    private var _binding: DialogQrisPaymentBinding? = null
    private val binding get() = _binding!!

    private var totalAmount: Double = 0.0
    private var onPaymentSuccess: (() -> Unit)? = null
    private var timer: CountDownTimer? = null

    companion object {
        fun show(
            fragmentManager: FragmentManager,
            totalAmount: Double,
            onSuccess: () -> Unit
        ) {
            QrisPaymentBottomSheet().apply {
                this.totalAmount = totalAmount
                this.onPaymentSuccess = onSuccess
            }.show(fragmentManager, "QrisPaymentBottomSheet")
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = DialogQrisPaymentBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.tvTotalPrice.text = totalAmount.toInt().toRupiah()
        binding.btnClose.setOnClickListener { dismiss() }
        
        startTimer()
        simulateAutomaticPayment()

        binding.btnCheckStatus.setOnClickListener {
            checkPaymentStatus()
        }
    }

    private fun startTimer() {
        timer = object : CountDownTimer(300000, 1000) { // 5 Minutes
            override fun onTick(millisUntilFinished: Long) {
                val minutes = (millisUntilFinished / 1000) / 60
                val seconds = (millisUntilFinished / 1000) % 60
                binding.tvTimer.text = String.format("%02d:%02d", minutes, seconds)
            }

            override fun onFinish() {
                binding.tvTimer.text = "00:00"
                Toast.makeText(context, "Waktu pembayaran habis", Toast.LENGTH_SHORT).show()
                dismiss()
            }
        }.start()
    }

    private fun simulateAutomaticPayment() {
        viewLifecycleOwner.lifecycleScope.launch {
            delay(3000) // 3 Seconds simulation
            onPaymentSuccess?.invoke()
            dismiss()
        }
    }

    private fun checkPaymentStatus() {
        Toast.makeText(context, "Memeriksa status pembayaran...", Toast.LENGTH_SHORT).show()
        // In real app, call API here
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
        timer?.cancel()
        _binding = null
    }
}
