package com.tian.ppob.ui.transform

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.tian.ppob.data.db.entities.OrderEntity
import com.tian.ppob.data.db.entities.OrderItemEntity
import com.tian.ppob.databinding.DialogPaymentBinding
import com.tian.ppob.utils.toRupiah
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class PaymentActivity : AppCompatActivity() {

    private val viewModel: TransformViewModel by viewModels()
    private lateinit var binding: DialogPaymentBinding
    private lateinit var orderItems: List<OrderItem>
    private var orderType: String = ""
    private var subtotal: Double = 0.0
    private var tax: Double = 0.0
    private var platformFee: Double = 0.0
    private var rounding: Double = 0.0
    private var total: Double = 0.0

    companion object {
        private const val EXTRA_ITEMS = "extra_items"
        private const val EXTRA_ORDER_TYPE = "extra_order_type"
        private const val EXTRA_SUBTOTAL = "extra_subtotal"
        private const val EXTRA_TAX = "extra_tax"
        private const val EXTRA_PLATFORM_FEE = "extra_platform_fee"
        private const val EXTRA_ROUNDING = "extra_rounding"
        private const val EXTRA_TOTAL = "extra_total"

        fun start(
            context: Context,
            items: List<OrderItem>,
            orderType: String,
            subtotal: Double,
            tax: Double,
            platformFee: Double,
            rounding: Double,
            total: Double
        ) {
            val intent = Intent(context, PaymentActivity::class.java).apply {
                putParcelableArrayListExtra(EXTRA_ITEMS, ArrayList(items))
                putExtra(EXTRA_ORDER_TYPE, orderType)
                putExtra(EXTRA_SUBTOTAL, subtotal)
                putExtra(EXTRA_TAX, tax)
                putExtra(EXTRA_PLATFORM_FEE, platformFee)
                putExtra(EXTRA_ROUNDING, rounding)
                putExtra(EXTRA_TOTAL, total)
            }
            context.startActivity(intent)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = DialogPaymentBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Hide ActionBar
        supportActionBar?.hide()

        loadIntentData()
        setupUI()
        setupPaymentSelection()
    }

    private fun loadIntentData() {
        orderItems = intent.getParcelableArrayListExtra<OrderItem>(EXTRA_ITEMS) ?: emptyList()
        orderType = intent.getStringExtra(EXTRA_ORDER_TYPE) ?: ""
        val tableNo = intent.getStringExtra("extra_table_no") ?: ""
        if (tableNo.isNotEmpty()) {
            binding.etTable.setText(tableNo)
        }
        subtotal = intent.getDoubleExtra(EXTRA_SUBTOTAL, 0.0)
        tax = intent.getDoubleExtra(EXTRA_TAX, 0.0)
        platformFee = intent.getDoubleExtra(EXTRA_PLATFORM_FEE, 0.0)
        rounding = intent.getDoubleExtra(EXTRA_ROUNDING, 0.0)
        total = intent.getDoubleExtra(EXTRA_TOTAL, 0.0)
    }

    private fun setupUI() {
        binding.tvTotalPrice.text = total.toInt().toRupiah()
        binding.btnBack.setOnClickListener { finish() }

        // Hide table number if Take Away
        if (orderType == "Take Away") {
            binding.labelTable.visibility = android.view.View.GONE
            binding.tilTable.visibility = android.view.View.GONE
        }

        binding.btnPay.setOnClickListener {
            val phone = binding.etPhone.text.toString()
            val email = binding.etEmail.text.toString()
            val tableNo = binding.etTable.text.toString()

            if (phone.isEmpty()) {
                binding.tilPhone.error = "Nomor telepon tidak boleh kosong"
                return@setOnClickListener
            }
            if (orderType == "Dine In" && tableNo.isEmpty()) {
                binding.tilTable.error = "Nomor meja tidak boleh kosong"
                return@setOnClickListener
            }
            if (!binding.cbTerms.isChecked) {
                Toast.makeText(this, "Harap setujui syarat dan ketentuan", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (binding.rbCash.isChecked) {
                CashPaymentBottomSheet.show(supportFragmentManager, total) { cashReceived, change ->
                    val orderData = createOrderData(phone, email, tableNo, "Tunai", cashReceived, change)
                    completeOrder(orderData)
                }
            } else if (binding.rbQris.isChecked) {
                QrisPaymentBottomSheet.show(supportFragmentManager, total) {
                    val orderData = createOrderData(phone, email, tableNo, "QRIS", 0.0, 0.0)
                    completeOrder(orderData)
                }
            } else if (binding.rbCard.isChecked) {
                CardPaymentBottomSheet.show(supportFragmentManager, total) {
                    val orderData = createOrderData(phone, email, tableNo, "Card", 0.0, 0.0)
                    completeOrder(orderData)
                }
            }
        }
    }

    private fun setupPaymentSelection() {
        binding.cardQris.setOnClickListener { selectPaymentMethod("QRIS") }
        binding.cardCard.setOnClickListener { selectPaymentMethod("CARD") }
        binding.cardCash.setOnClickListener { selectPaymentMethod("CASH") }
    }

    private fun selectPaymentMethod(method: String) {
        binding.rbQris.isChecked = method == "QRIS"
        binding.rbCard.isChecked = method == "CARD"
        binding.rbCash.isChecked = method == "CASH"
    }

    private fun createOrderData(
        phone: String,
        email: String,
        tableNo: String,
        method: String,
        cashReceived: Double,
        change: Double
    ): OrderData {
        return OrderData(
            customerPhone = phone,
            customerEmail = email,
            tableNo = tableNo,
            orderType = method,
            items = orderItems,
            subtotal = subtotal,
            tax = tax,
            platformFee = platformFee,
            rounding = rounding,
            total = total,
            cashReceived = cashReceived,
            changeAmount = change
        )
    }

    private fun completeOrder(orderData: OrderData) {
        val orderId = "TS-${System.currentTimeMillis()}"
        val orderEntity = OrderEntity(
            orderId = orderId,
            date = System.currentTimeMillis(),
            customerPhone = orderData.customerPhone,
            customerEmail = orderData.customerEmail,
            tableNo = orderData.tableNo,
            paymentMethod = orderData.orderType,
            subtotal = orderData.subtotal,
            tax = orderData.tax,
            platformFee = orderData.platformFee,
            rounding = orderData.rounding,
            total = orderData.total,
            cashReceived = orderData.cashReceived,
            changeAmount = orderData.changeAmount
        )
        
        val itemEntities = orderData.items.map { 
            OrderItemEntity(
                parentOrderId = orderId,
                name = it.name,
                qty = it.qty,
                price = it.price,
                note = it.note
            )
        }

        viewModel.saveOrder(orderEntity, itemEntities)
        // Tandai meja sebagai TERISI (Merah) setelah pembayaran berhasil
        viewModel.updateTableStatus(orderData.tableNo, "OCCUPIED", orderId)

        setResult(RESULT_OK)
        ReceiptBottomSheet.show(supportFragmentManager, orderData)
    }
}
