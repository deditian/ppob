package com.tian.ppob.base

import android.app.Dialog
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.viewbinding.ViewBinding


abstract class BaseFragment<VBinding : ViewBinding> : Fragment() {


    private var _binding: VBinding? = null
    val binding get() = _binding!!

    private lateinit var progressDialog: Dialog
    abstract fun getViewBinding(): VBinding



    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initView()
        lifecycleScope.launchWhenStarted {
            onPostCreate()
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