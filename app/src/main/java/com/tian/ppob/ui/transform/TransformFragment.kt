package com.tian.ppob.ui.transform

import android.Manifest.permission.READ_EXTERNAL_STORAGE
import android.Manifest.permission.READ_MEDIA_IMAGES
import android.app.Dialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.res.ResourcesCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.tian.ppob.R
import com.tian.ppob.base.BaseFragment
import com.tian.ppob.data.db.entities.ShoppingItem
import com.tian.ppob.data.viewModel.ShoppingViewModel
import com.tian.ppob.databinding.DialogResultBinding
import com.tian.ppob.databinding.FragmentTransformBinding
import com.tian.ppob.databinding.ItemTransformBinding
import com.tian.ppob.model.Resource
import com.tian.ppob.utils.ImageHelper
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch


@AndroidEntryPoint
class TransformFragment : BaseFragment<FragmentTransformBinding>() {

    val viewModel : TransformViewModel by viewModels()
    override fun getViewBinding() = FragmentTransformBinding.inflate(layoutInflater)

    private val adapter = TransFormAdapter {
            if (it.name.isNotEmpty()){}
            else{}
    }
    val requestPermessionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
        // Check if the permission is granted
        if (isGranted) {
//            launchNewPhotoPicker()
//            Toast.makeText(this, "Permission Granted", Toast.LENGTH_LONG).show()
        } else {
            // Show a toast message asking the user to grant the permission
//            Toast.makeText(this, "Please grant permission", Toast.LENGTH_LONG).show()
        }
    }

    override fun initView() {
        binding.recyclerviewTransform.let {
            it.layoutManager = LinearLayoutManager(context)
            it.adapter = adapter
        }

        viewModel.getAllShoppingItem().observe(viewLifecycleOwner) { data->
            adapter.submitList(data.reversed())
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) { requestPermessionLauncher.launch(READ_MEDIA_IMAGES) }
        else { requestPermessionLauncher.launch(READ_EXTERNAL_STORAGE) }


        binding.fab.setOnClickListener {
            AddShoppingItemBottomSheet.show(parentFragmentManager,  "add-shop", object : onCallbackAddShopping{
                override fun addShopping(product: ShoppingItem) {
                    viewModel.insert(product)
                }
            })
        }
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        lifecycleScope.launchWhenStarted {
            viewModel.insertResponse.observe(viewLifecycleOwner) { response ->
                response?.let {
                    when (it) {
                        is Resource.Loading -> {}
                        is Resource.Success -> {
                            it.data?.let { it1 -> showAddDialog(it1.name) }
                        }
                        is Resource.Error -> {}
                    }
                }

            }
        }
    }


    private fun showAddDialog(name: String){
        val progressDialog = Dialog(requireContext()).apply {
            requestWindowFeature(Window.FEATURE_NO_TITLE)
            val binding = DialogResultBinding.inflate(LayoutInflater.from(requireContext()))
            this.window?.setBackgroundDrawableResource(android.R.color.transparent)
            setContentView(binding.root)
            setCancelable(false)
            binding.tvTitle.text = name
            binding.tvDescription.text = getString(R.string.success_add)

        }
        try {
            if (!progressDialog.isShowing) progressDialog.show()
        } catch (e: Exception) {
            e.printStackTrace()
        }  finally {
            CoroutineScope(Dispatchers.Main).launch {
              delay(2000)
              progressDialog.dismiss()
            }

        }

    }


}