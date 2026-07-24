package com.tian.ppob.ui.slideshow

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.github.mikephil.charting.data.*
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.github.mikephil.charting.utils.ColorTemplate
import com.tian.ppob.data.db.DailyRevenue
import com.tian.ppob.data.db.PaymentStat
import com.tian.ppob.data.db.TopProduct
import com.tian.ppob.databinding.FragmentSlideshowBinding
import com.tian.ppob.utils.toRupiah
import dagger.hilt.android.AndroidEntryPoint
import java.text.SimpleDateFormat
import java.util.*

@AndroidEntryPoint
class SlideshowFragment : Fragment() {

    private var _binding: FragmentSlideshowBinding? = null
    private val binding get() = _binding!!
    
    private val viewModel: SlideshowViewModel by viewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentSlideshowBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        observeReportData()
    }

    private fun observeReportData() {
        viewModel.reportSummary.observe(viewLifecycleOwner) { summary ->
            if (summary.totalOrdersMonth == 0) {
                binding.layoutEmptyLaporan.visibility = View.VISIBLE
                binding.nsvContent.visibility = View.GONE
            } else {
                binding.layoutEmptyLaporan.visibility = View.GONE
                binding.nsvContent.visibility = View.VISIBLE
                
                binding.tvRevenueToday.text = summary.totalRevenueToday.toInt().toRupiah()
                binding.tvOrdersToday.text = summary.totalOrdersToday.toString()
                binding.tvAvgTransaction.text = summary.avgTransactionValue.toInt().toRupiah()
                
                binding.tvRevenueMonth.text = summary.totalRevenueMonth.toInt().toRupiah()
                binding.tvOrdersMonth.text = "${summary.totalOrdersMonth} Pesanan"
            }
        }

        viewModel.topProducts.observe(viewLifecycleOwner) { products ->
            populateTopProducts(products)
        }

        viewModel.paymentStats.observe(viewLifecycleOwner) { stats ->
            populatePaymentStats(stats)
        }

        viewModel.dailyRevenue.observe(viewLifecycleOwner) { revenueList ->
            populateRevenueChart(revenueList)
        }
    }

    private fun populateRevenueChart(revenueList: List<DailyRevenue>) {
        if (revenueList.isEmpty()) {
            binding.lineChartRevenue.visibility = View.GONE
            return
        }
        binding.lineChartRevenue.visibility = View.VISIBLE

        val entries = revenueList.mapIndexed { index, data ->
            Entry(index.toFloat(), data.revenue.toFloat())
        }

        val dataSet = LineDataSet(entries, "Pendapatan")
        dataSet.color = ContextCompat.getColor(requireContext(), com.tian.ppob.R.color.primary_active)
        dataSet.valueTextColor = ContextCompat.getColor(requireContext(), com.tian.ppob.R.color.black)
        dataSet.setDrawFilled(true)
        dataSet.fillColor = ContextCompat.getColor(requireContext(), com.tian.ppob.R.color.primary_active)
        dataSet.mode = LineDataSet.Mode.CUBIC_BEZIER

        val lineData = LineData(dataSet)
        binding.lineChartRevenue.data = lineData

        val sdf = SimpleDateFormat("dd/MM", Locale.getDefault())
        binding.lineChartRevenue.xAxis.valueFormatter = IndexAxisValueFormatter(revenueList.map { 
            sdf.format(Date(it.day))
        })
        binding.lineChartRevenue.xAxis.position = com.github.mikephil.charting.components.XAxis.XAxisPosition.BOTTOM
        binding.lineChartRevenue.description.isEnabled = false
        binding.lineChartRevenue.animateX(1000)
        binding.lineChartRevenue.invalidate()
    }

    private fun populateTopProducts(products: List<TopProduct>) {
        if (products.isEmpty()) {
            binding.barChartProducts.visibility = View.GONE
            return
        }
        binding.barChartProducts.visibility = View.VISIBLE

        val entries = products.mapIndexed { index, product ->
            BarEntry(index.toFloat(), product.totalQty.toFloat())
        }

        val dataSet = BarDataSet(entries, "Produk Terlaris")
        dataSet.colors = ColorTemplate.MATERIAL_COLORS.toList()
        
        val barData = BarData(dataSet)
        binding.barChartProducts.data = barData
        binding.barChartProducts.xAxis.valueFormatter = IndexAxisValueFormatter(products.map { it.name })
        binding.barChartProducts.xAxis.position = com.github.mikephil.charting.components.XAxis.XAxisPosition.BOTTOM
        binding.barChartProducts.xAxis.granularity = 1f
        binding.barChartProducts.description.isEnabled = false
        binding.barChartProducts.animateY(1000)
        binding.barChartProducts.invalidate()
    }

    private fun populatePaymentStats(stats: List<PaymentStat>) {
        if (stats.isEmpty()) {
            binding.pieChartPayment.visibility = View.GONE
            return
        }
        binding.pieChartPayment.visibility = View.VISIBLE

        val entries = stats.map { stat ->
            PieEntry(stat.count.toFloat(), stat.paymentMethod)
        }

        val dataSet = PieDataSet(entries, "")
        dataSet.colors = ColorTemplate.COLORFUL_COLORS.toList()
        dataSet.valueTextSize = 12f
        dataSet.valueTextColor = ContextCompat.getColor(requireContext(), com.tian.ppob.R.color.white)

        val pieData = PieData(dataSet)
        binding.pieChartPayment.data = pieData
        binding.pieChartPayment.description.isEnabled = false
        binding.pieChartPayment.centerText = "Metode"
        binding.pieChartPayment.animateXY(1000, 1000)
        binding.pieChartPayment.invalidate()
    }

    private fun createRow(label: String, value: String): View {
        val layout = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            setPadding(0, 8, 0, 8)
        }

        val tvLabel = TextView(context).apply {
            text = label
            setTextColor(ContextCompat.getColor(context, com.tian.ppob.R.color.black))
            textSize = 14f
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        }

        val tvValue = TextView(context).apply {
            text = value
            setTextColor(ContextCompat.getColor(context, com.tian.ppob.R.color.primary_active))
            textSize = 14f
            textStyle = android.graphics.Typeface.BOLD
        }

        layout.addView(tvLabel)
        layout.addView(tvValue)
        return layout
    }

    private fun addEmptyState(layout: LinearLayout, message: String) {
        val tv = TextView(context).apply {
            text = message
            gravity = android.view.Gravity.CENTER
            setPadding(0, 24, 0, 24)
            setTextColor(ContextCompat.getColor(context, com.tian.ppob.R.color.light_20))
        }
        layout.addView(tv)
    }

    private var TextView.textStyle: Int
        get() = 0
        set(value) { setTypeface(null, value) }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
