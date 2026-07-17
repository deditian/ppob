package com.tian.ppob.ui.transform

import android.Manifest.permission.READ_EXTERNAL_STORAGE
import android.Manifest.permission.READ_MEDIA_IMAGES
import android.os.Build
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.tian.ppob.base.BaseFragment
import com.tian.ppob.data.db.entities.ShoppingItem
import com.tian.ppob.databinding.FragmentTransformBinding
import com.tian.ppob.model.Resource
import com.tian.ppob.utils.AddDialogFragment
import dagger.hilt.android.AndroidEntryPoint


@AndroidEntryPoint
class TransformFragment : BaseFragment<FragmentTransformBinding>() {

    val viewModel : TransformViewModel by viewModels()
    override fun getViewBinding() = FragmentTransformBinding.inflate(layoutInflater)

    private val adapter = TransFormAdapter(
        onItemClick = {
            if (it.name.isNotEmpty()) {}
            else {}
        },
        onPlusClick = { _, _ ->
            updateCheckoutBar()
        },
        onMinusClick = { _, _ ->
            updateCheckoutBar()
        }
    )

    private fun updateCheckoutBar() {
        val total = adapter.getTotalOrderCount()
        binding.cardCheckout?.visibility = if (total > 0) android.view.View.VISIBLE else android.view.View.GONE
        binding.tvTotalItems?.text = if (total > 0) "$total Items" else ""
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

        viewModel.getAllShoppingItem()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) { requestPermessionLauncher.launch(READ_MEDIA_IMAGES) }
        else { requestPermessionLauncher.launch(READ_EXTERNAL_STORAGE) }


        binding.fab.setOnClickListener {
            AddShoppingItemBottomSheet.show(parentFragmentManager,  "add-shop", object : onCallbackAddShopping{
                override fun addShopping(product: ShoppingItem) {
                    viewModel.insert(product)
                    viewModel.insertResponse.observe(viewLifecycleOwner) { response ->
                        response?.let {
                            when (it) {
                                is Resource.Loading -> showProgress()
                                is Resource.Success -> {
                                    hideProgress()
                                    viewModel.checkName(it.data.name)
                                    viewModel.checkName.observe(viewLifecycleOwner) { response ->
                                        response?.let {
                                            when (it) {
                                                is Resource.Loading -> { showProgress()}
                                                is Resource.Success -> {
                                                    hideProgress()
                                                    AddDialogFragment(it.data.name).show(childFragmentManager, "AddDialog")
                                                }
                                                is Resource.Error -> {
                                                    hideProgress()
                                                }
                                            }
                                        }

                                    }
                                }

                                is Resource.Error -> {
                                    hideProgress()
                                }
                            }
                        }

                    }
                }
            })
        }

        binding.cardCheckout?.setOnClickListener {
            val selectedItems = adapter.getSelectedItems()
            CheckoutBottomSheet.show(parentFragmentManager, selectedItems) { orderData ->
                // Data order sudah terkumpul (nama, meja, tipe, items + note)
                Toast.makeText(context, "Pesanan ${orderData.customerName} diproses!", Toast.LENGTH_LONG).show()
                
                // Clear pesanan setelah checkout
                adapter.clearOrders()
                updateCheckoutBar()
            }
        }
    }

    override fun onPostCreate() {
        viewModel.allProduct.observe(viewLifecycleOwner) { response ->
            response?.let {
                when (it) {
                    is Resource.Loading -> showProgress()
                    is Resource.Success -> {
                        hideProgress()
                        adapter.submitList(it.data.reversed())
                    }
                    is Resource.Error -> { hideProgress() }
                }
            }

        }









    }


}