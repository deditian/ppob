package com.tian.ppob.ui.transform

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.tian.ppob.databinding.FragmentProductListBinding
import com.tian.ppob.model.Resource
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class ProductListFragment : Fragment() {

    private var _binding: FragmentProductListBinding? = null
    private val binding get() = _binding!!
    
    private val viewModel: TransformViewModel by viewModels({ requireParentFragment() })
    private var category: String = "All"

    private val adapter = TransFormAdapter(
        onItemClick = { item ->
            ProductDetailBottomSheet.show(
                childFragmentManager,
                item,
                viewModel.orderCounts.value[item.id] ?: 0
            ) { clickedItem, count, note ->
                viewModel.updateOrderCount(clickedItem.id ?: -1, count)
                viewModel.updateOrderNote(clickedItem.id ?: -1, note)
            }
        },
        onPlusClick = { item, count -> viewModel.updateOrderCount(item.id ?: -1, count) },
        onMinusClick = { item, count -> viewModel.updateOrderCount(item.id ?: -1, count) }
    )

    companion object {
        private const val ARG_CATEGORY = "arg_category"
        fun newInstance(category: String): ProductListFragment {
            return ProductListFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_CATEGORY, category)
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        category = arguments?.getString(ARG_CATEGORY) ?: "All"
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentProductListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        binding.rvProducts.apply {
            layoutManager = LinearLayoutManager(context)
            this.adapter = this@ProductListFragment.adapter
        }

        viewModel.allProduct.observe(viewLifecycleOwner) { response ->
            if (response is Resource.Success) {
                val filteredList = if (category == "Semua Menu") {
                    response.data
                } else {
                    response.data.filter { it.category == category }
                }
                adapter.submitList(filteredList.reversed().map { TransformListItem.Item(it) })
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.orderCounts.collectLatest { counts ->
                adapter.setOrderCounts(counts)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
