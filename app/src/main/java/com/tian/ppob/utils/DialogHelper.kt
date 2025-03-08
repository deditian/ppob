package com.tian.ppob.utils

import android.app.Dialog
import android.os.Bundle
import android.view.Window
import androidx.fragment.app.DialogFragment
import androidx.lifecycle.lifecycleScope
import com.tian.ppob.R
import com.tian.ppob.databinding.DialogResultBinding
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class AddDialogFragment(private val name: String) : DialogFragment() {

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val dialog = Dialog(requireContext())
        val binding = DialogResultBinding.inflate(layoutInflater)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setContentView(binding.root)
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialog.setCancelable(false)

        binding.tvTitle.text = name
        binding.tvDescription.text = getString(R.string.success_add)

        lifecycleScope.launch {
            delay(2000)
            dismiss()
        }

        return dialog
    }
}