package com.tian.ppob.ui.transform

import android.Manifest.permission.READ_EXTERNAL_STORAGE
import android.Manifest.permission.READ_MEDIA_IMAGES
import android.content.Intent
import android.os.Build
import android.view.View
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
import com.tian.ppob.data.db.entities.OrderEntity
import com.tian.ppob.data.db.entities.OrderItemEntity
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

    private val categoryList = mutableListOf<String>()
    private var isAddingProduct = false
    private var isUserScrolling = false

    private val adapter = TransFormAdapter(
        onItemClick = { item ->
            ProductDetailBottomSheet.show(childFragmentManager, item, viewModel.orderCounts.value[item.id] ?: 0) { clickedItem, count, note ->
                viewModel.updateOrderCount(clickedItem.id ?: -1, count)
                viewModel.updateOrderNote(clickedItem.id ?: -1, note)
            }
        },
        onPlusClick = { item, count -> viewModel.updateOrderCount(item.id ?: -1, count) },
        onMinusClick = { item, count -> viewModel.updateOrderCount(item.id ?: -1, count) }
    )

    private val paymentLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == android.app.Activity.RESULT_OK) {
            viewModel.clearOrders()
        }
    }

    override fun initView() {
        // Sembunyikan ActionBar default agar tidak double dengan header rounded
        (activity as? AppCompatActivity)?.supportActionBar?.hide()

        setupRecyclerView()
        setupSearchView()
        observeCategories()
        observeAllProducts()
        observeOrderCounts()
        setupInsertObservers()
        
        viewModel.getAllShoppingItem()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) { requestPermessionLauncher.launch(READ_MEDIA_IMAGES) }
        else { requestPermessionLauncher.launch(READ_EXTERNAL_STORAGE) }

        binding.btnAddItem?.setOnClickListener {
            AddShoppingItemBottomSheet.show(childFragmentManager, "add-shop", object : onCallbackAddShopping {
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

            CheckoutBottomSheet.show(parentFragmentManager, selectedItems, notes, 
                onProcess = { items, type, table, sub, tax, fee, round, total ->
                    val intent = Intent(requireContext(), PaymentActivity::class.java).apply {
                        putParcelableArrayListExtra("extra_items", ArrayList(items))
                        putExtra("extra_order_type", type)
                        putExtra("extra_table_no", table)
                        putExtra("extra_subtotal", sub)
                        putExtra("extra_tax", tax)
                        putExtra("extra_platform_fee", fee)
                        putExtra("extra_rounding", round)
                        putExtra("extra_total", total)
                    }
                    paymentLauncher.launch(intent)
                }
            )
        }
    }

    private fun setupSearchView() {
        binding.searchView?.setOnQueryTextListener(object : androidx.appcompat.widget.SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                return false
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                val hasResults = adapter.filter(newText ?: "")
                if (newText.isNullOrEmpty()) {
                    binding.layoutSearchEmpty?.visibility = View.GONE
                    binding.rvMainProducts?.visibility = View.VISIBLE
                    binding.tabLayout?.visibility = View.VISIBLE
                } else {
                    binding.layoutSearchEmpty?.visibility = if (hasResults) View.GONE else View.VISIBLE
                    binding.rvMainProducts?.visibility = if (hasResults) View.VISIBLE else View.GONE
                    binding.tabLayout?.visibility = if (hasResults) View.VISIBLE else View.GONE
                }
                return true
            }
        })
    }

    private fun setupRecyclerView() {
        binding.rvMainProducts?.layoutManager = LinearLayoutManager(context)
        binding.rvMainProducts?.adapter = adapter

        binding.rvMainProducts?.addOnScrollListener(object : androidx.recyclerview.widget.RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: androidx.recyclerview.widget.RecyclerView, dx: Int, dy: Int) {
                if (isUserScrolling) return
                
                if (recyclerView.scrollState != androidx.recyclerview.widget.RecyclerView.SCROLL_STATE_IDLE) {
                    val layoutManager = recyclerView.layoutManager as LinearLayoutManager
                    val firstPos = layoutManager.findFirstVisibleItemPosition()
                    
                    if (firstPos == 0) {
                        if (binding.tabLayout?.selectedTabPosition != 0) {
                            binding.tabLayout?.getTabAt(0)?.select()
                        }
                        return
                    }

                    val currentCategory = adapter.getCategoryAtPosition(firstPos)
                    if (currentCategory != null) {
                        val tabPos = categoryList.indexOf(currentCategory)
                        if (tabPos != -1 && binding.tabLayout?.selectedTabPosition != tabPos) {
                            isUserScrolling = true 
                            binding.tabLayout?.getTabAt(tabPos)?.select()
                            binding.rvMainProducts?.post { isUserScrolling = false }
                        }
                    }
                }
            }
        })

        binding.tabLayout?.addOnTabSelectedListener(object : com.google.android.material.tabs.TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: com.google.android.material.tabs.TabLayout.Tab) {
                if (isUserScrolling) return
                val categoryName = categoryList[tab.position]
                val pos = if (tab.position == 0) 0 else adapter.getPositionOfCategory(categoryName)
                if (pos != -1) {
                    isUserScrolling = true
                    (binding.rvMainProducts?.layoutManager as LinearLayoutManager).scrollToPositionWithOffset(pos, 0)
                    binding.rvMainProducts?.postDelayed({ isUserScrolling = false }, 100)
                }
            }
            override fun onTabUnselected(tab: com.google.android.material.tabs.TabLayout.Tab) {}
            override fun onTabReselected(tab: com.google.android.material.tabs.TabLayout.Tab) {
                onTabSelected(tab)
            }
        })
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

    private fun observeAllProducts() {
        viewModel.allProduct.observe(viewLifecycleOwner) { resource ->
            if (resource is Resource.Success) {
                val groupedItems = mutableListOf<TransformListItem>()
                val allData = resource.data
                
                if (allData.isEmpty()) {
                    binding.layoutEmptyKasir?.visibility = View.VISIBLE
                    binding.layoutSearchEmpty?.visibility = View.GONE
                    binding.rvMainProducts?.visibility = View.GONE
                    binding.tabLayout?.visibility = View.GONE
                } else {
                    binding.layoutEmptyKasir?.visibility = View.GONE
                    binding.layoutSearchEmpty?.visibility = View.GONE
                    binding.rvMainProducts?.visibility = View.VISIBLE
                    binding.tabLayout?.visibility = View.VISIBLE
                    
                    categoryList.forEach { category ->
                        val categoryItems = allData.filter { it.category == category }
                        if (categoryItems.isNotEmpty()) {
                            groupedItems.add(TransformListItem.Header(category))
                            categoryItems.reversed().forEach { groupedItems.add(TransformListItem.Item(it)) }
                        }
                    }
                }
                adapter.submitList(groupedItems)
            }
        }
    }

    private fun observeCategories() {
        viewModel.categories.observe(viewLifecycleOwner) { dbCategories ->
            categoryList.clear()
            categoryList.add("Semua Menu")
            categoryList.addAll(dbCategories)
            
            binding.tabLayout?.removeAllTabs()
            categoryList.forEach { category ->
                val tab = binding.tabLayout?.newTab()
                tab?.text = category.lowercase().replaceFirstChar { it.uppercase() }
                binding.tabLayout?.addTab(tab!!)
            }
            viewModel.getAllShoppingItem()
        }
    }

    private fun observeOrderCounts() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.orderCounts.collect { counts ->
                    adapter.setOrderCounts(counts)
                    val total = counts.values.sum()
                    binding.cardCheckout?.visibility = if (total > 0) android.view.View.VISIBLE else android.view.View.GONE
                    binding.tvTotalItems?.text = if (total > 0) "$total Items" else ""
                }
            }
        }
    }

    override fun onPostCreate() {
    }

    val requestPermessionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
    }
}
