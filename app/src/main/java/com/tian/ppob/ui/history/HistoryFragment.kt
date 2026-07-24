package com.tian.ppob.ui.history

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.tian.ppob.data.db.entities.OrderEntity
import com.tian.ppob.databinding.FragmentHistoryBinding
import com.tian.ppob.ui.transform.*
import com.tian.ppob.utils.toRupiah
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class HistoryFragment : Fragment() {

    private var _binding: FragmentHistoryBinding? = null
    private val binding get() = _binding!!
    
    private val viewModel: TransformViewModel by viewModels()
    private lateinit var adapter: HistoryAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentHistoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        observeOrders()
    }

    private fun setupRecyclerView() {
        adapter = HistoryAdapter { order ->
            showOrderDetail(order)
        }
        binding.rvHistory.adapter = adapter
    }

    private fun observeOrders() {
        viewModel.allOrders.observe(viewLifecycleOwner) { orders ->
            if (orders.isNullOrEmpty()) {
                binding.layoutEmptyHistory.visibility = View.VISIBLE
                binding.rvHistory.visibility = View.GONE
                updateSummary(emptyList())
            } else {
                binding.layoutEmptyHistory.visibility = View.GONE
                binding.rvHistory.visibility = View.VISIBLE
                adapter.submitList(orders)
                updateSummary(orders)
            }
        }
    }

    private fun updateSummary(orders: List<OrderEntity>) {
        val totalRevenue = orders.sumOf { it.total }
        binding.tvTotalRevenue.text = totalRevenue.toInt().toRupiah()
        binding.tvTotalOrders.text = "${orders.size} Transaksi Berhasil"
    }

    private fun showOrderDetail(order: OrderEntity) {
        viewLifecycleOwner.lifecycleScope.launch {
            val items = viewModel.repository.getOrderItems(order.orderId).map { 
                OrderItem(it.name, it.qty, it.price, it.note)
            }
            
            val orderData = OrderData(
                customerPhone = order.customerPhone,
                customerEmail = order.customerEmail,
                tableNo = order.tableNo,
                orderType = order.paymentMethod,
                items = items,
                subtotal = order.subtotal,
                tax = order.tax,
                platformFee = order.platformFee,
                rounding = order.rounding,
                total = order.total,
                cashReceived = order.cashReceived,
                changeAmount = order.changeAmount
            )
            
            ReceiptBottomSheet.show(parentFragmentManager, orderData)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
