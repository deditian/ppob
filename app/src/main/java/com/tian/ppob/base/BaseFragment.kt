package com.tian.ppob.base

import android.app.Dialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.viewbinding.ViewBinding
import com.tian.ppob.databinding.DialogProgressBinding
import kotlinx.coroutines.launch


abstract class BaseFragment<VBinding : ViewBinding> : Fragment() {


    private var _binding: VBinding? = null
    val binding get() = _binding!!

    private lateinit var progressDialog: Dialog
    abstract fun getViewBinding(): VBinding


    protected fun showProgress() {
        if (!this::progressDialog.isInitialized) {
            progressDialog = Dialog(requireContext()).apply {
                requestWindowFeature(Window.FEATURE_NO_TITLE)
                val binding = DialogProgressBinding.inflate(LayoutInflater.from(requireContext()))
                window?.setBackgroundDrawableResource(android.R.color.transparent)
                setContentView(binding.root)
                setCancelable(false)
                window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
                if (!isShowing) show()
            }
        } else {
            if (!progressDialog.isShowing) progressDialog.show()

        }
    }

    protected fun hideProgress() {
        if (this::progressDialog.isInitialized && progressDialog.isShowing) progressDialog.dismiss()
    }



    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initView()
        onPostCreate()
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        lifecycleScope.launch {
            lifecycle.repeatOnLifecycle(Lifecycle.State.CREATED) {

            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = getViewBinding()
        return binding.root
    }

    open fun handleActionLink(uri: Uri) {}

    abstract fun initView()
    abstract fun onPostCreate()
}