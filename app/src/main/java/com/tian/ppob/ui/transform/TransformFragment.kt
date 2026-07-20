package com.tian.ppob.ui.transform

import android.Manifest.permission.READ_EXTERNAL_STORAGE
import android.Manifest.permission.READ_MEDIA_IMAGES
import android.content.Intent
import android.os.Build
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.google.android.material.tabs.TabLayoutMediator
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.launch
import androidx.appcompat.app.AppCompatActivity
import com.tian.ppob.base.BaseFragment
import com.tian.ppob.data.db.entities.ShoppingItem
import com.tian.ppob.databinding.FragmentTransformBinding
import com.tian.ppob.model.Resource
import com.tian.ppob.utils.AddDialogFragment
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collect


@AndroidEntryPoint
class TransformFragment : BaseFragment<FragmentTransformBinding>() {

    val viewModel : TransformViewModel by viewModels()
    override fun getViewBinding() = FragmentTransformBinding.inflate(layoutInflater)

    private val categoryList = mutableListOf("Semua Menu")
    private var isAddingProduct = false

    private val paymentLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == android.app.Activity.RESULT_OK) {
            viewModel.clearOrders()
        }
    }

    override fun initView() {
        // Sembunyikan ActionBar default agar tidak double dengan header rounded
        (activity as? AppCompatActivity)?.supportActionBar?.hide()

        observeCategories()
        observeOrderCounts()
        setupInsertObservers()
        
        viewModel.getAllShoppingItem()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) { requestPermessionLauncher.launch(READ_MEDIA_IMAGES) }
        else { requestPermessionLauncher.launch(READ_EXTERNAL_STORAGE) }

        binding.btnAddItem?.setOnClickListener {
            AddShoppingItemBottomSheet.show(parentFragmentManager, "add-shop", object : onCallbackAddShopping {
                override fun addShopping(product: ShoppingItem) {
                    isAddingProduct = true
                    viewModel.insert(product)
                }
            })
        }

        binding.cardCheckout?.setOnClickListener {
            val allItems = (viewModel.allProduct.value as? Resource.Success)?.data ?: emptyList()
            val counts = viewModel.orderCounts.value
            val notes = viewModel.orderNotes.value
            val selectedItems = allItems.filter { (counts[it.id] ?: 0) > 0 }
                .map { it to (counts[it.id] ?: 0) }

            CheckoutBottomSheet.show(parentFragmentManager, selectedItems, notes) { items, type, sub, tax, fee, round, total ->
                val intent = Intent(requireContext(), PaymentActivity::class.java).apply {
                    putParcelableArrayListExtra("extra_items", ArrayList(items))
                    putExtra("extra_order_type", type)
                    putExtra("extra_subtotal", sub)
                    putExtra("extra_tax", tax)
                    putExtra("extra_platform_fee", fee)
                    putExtra("extra_rounding", round)
                    putExtra("extra_total", total)
                }
                paymentLauncher.launch(intent)
            }
        }
    }

    private fun setupInsertObservers() {
        viewModel.insertResponse.observe(viewLifecycleOwner) { response ->
            if (!isAddingProduct) return@observe
            response?.let {
                when (it) {
                    is Resource.Loading -> showProgress()
                    is Resource.Success -> {
                        hideProgress()
                        viewModel.checkName(it.data.name)
                    }
                    is Resource.Error -> {
                        hideProgress()
                        isAddingProduct = false
                    }
                }
            }
        }

        viewModel.checkName.observe(viewLifecycleOwner) { response ->
            if (!isAddingProduct) return@observe
            response?.let { res ->
                when (res) {
                    is Resource.Loading -> showProgress()
                    is Resource.Success -> {
                        hideProgress()
                        AddDialogFragment(res.data.name).show(childFragmentManager, "AddDialog")
                        isAddingProduct = false
                    }
                    is Resource.Error -> {
                        hideProgress()
                        isAddingProduct = false
                    }
                }
            }
        }
    }

    private fun observeCategories() {
        viewModel.categories.observe(viewLifecycleOwner) { dbCategories ->
            val newList = mutableListOf("Semua Menu")
            newList.addAll(dbCategories)
            
            // Update list dan refresh ViewPager
            categoryList.clear()
            categoryList.addAll(newList)
            setupViewPager()
        }
    }

    private fun setupViewPager() {
        val adapter = object : FragmentStateAdapter(childFragmentManager, viewLifecycleOwner.lifecycle) {
            override fun getItemCount(): Int = categoryList.size
            override fun createFragment(position: Int): androidx.fragment.app.Fragment {
                return ProductListFragment.newInstance(categoryList[position])
            }
        }
        binding.viewPager?.adapter = adapter
        
        binding.tabLayout?.let { tabLayout ->
            binding.viewPager?.let { viewPager ->
                TabLayoutMediator(tabLayout, viewPager) { tab, position ->
                    if (position < categoryList.size) {
                        val text = categoryList[position]
                        tab.text = text.lowercase().replaceFirstChar { it.uppercase() }
                    }
                }.attach()
            }
        }
    }

    private fun observeOrderCounts() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.orderCounts.collect { counts ->
                    val total = counts.values.sum()
                    binding.cardCheckout?.visibility = if (total > 0) android.view.View.VISIBLE else android.view.View.GONE
                    binding.tvTotalItems?.text = if (total > 0) "$total Items" else ""
                }
            }
        }
    }

    override fun onPostCreate() {
        // ViewModel observation is now mostly handled in ProductListFragment and observeOrderCounts
    }

    val requestPermessionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
        // ...
    }
}
