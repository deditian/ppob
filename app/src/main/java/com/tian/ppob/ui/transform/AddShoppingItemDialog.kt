package com.tian.ppob.ui.transform

import android.graphics.BitmapFactory
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.widget.doOnTextChanged
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.viewModels
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.tian.ppob.R
import com.tian.ppob.data.db.entities.ShoppingItem
import com.tian.ppob.databinding.DialogAddShoppingItemBinding
import com.tian.ppob.utils.ImageHelper
import com.tian.ppob.utils.showToast
import dagger.hilt.android.AndroidEntryPoint
import org.apache.poi.ss.usermodel.WorkbookFactory
import java.io.InputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

@AndroidEntryPoint
class AddShoppingItemBottomSheet : BottomSheetDialogFragment() {

    private val viewModel: TransformViewModel by viewModels({ requireParentFragment() })
    var onCallback : onCallbackAddShopping? = null
    var imageBase64 : String? = null
    companion object {
        fun show(supportFragmentManager: FragmentManager,tag: String
                 ,onCallbackAddShopping: onCallbackAddShopping
        ) : AddShoppingItemBottomSheet {
            return AddShoppingItemBottomSheet().also {
//                it.arguments = Bundle().apply {
//                    putParcelable("CustomerInfo", customerInfo)
//                    putParcelable("NominalTopUp", nominalTopUp)
//                }
                it.onCallback = onCallbackAddShopping
                it.isCancelable = false
                it.show(supportFragmentManager, tag)
            }
        }

    }



    private var _binding: DialogAddShoppingItemBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = DialogAddShoppingItemBinding.inflate(inflater, container, false)
        return binding.root
    }



    val newPhotoPiker = registerForActivityResult(ActivityResultContracts.GetContent()){ uri ->
        uri?.let {
            binding.imgPictureProduct.setImageURI(uri)
            binding.layoutImagePlaceholder.visibility = View.GONE

            val inputStream = context?.contentResolver?.openInputStream(uri)
            val image = BitmapFactory.decodeStream(inputStream)
            imageBase64 = ImageHelper.encodeImage(image)
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupCategorySpinner()

        binding.cardImagePicker.setOnClickListener { newPhotoPiker.launch("image/*") }

        binding.tiProductName.editText?.doOnTextChanged { _, _, _, _ ->
            val count = binding.tiProductName.editText!!.text.length
            binding.tiProductName.isErrorEnabled = count == 0
            if (count == 0) binding.tiProductName.error = getString(R.string.empty_product_name)
        }

        binding.tiPrice.editText?.doOnTextChanged { _, _, _, _ ->
            val count = binding.tiPrice.editText!!.text.length
            binding.tiPrice.isErrorEnabled = count == 0
            if (count == 0) binding.tiPrice.error = getString(R.string.empty_price)
        }

        binding.tiQty.editText?.doOnTextChanged { _, _, _, _ ->
            val count = binding.tiQty.editText!!.text.length
            binding.tiQty.isErrorEnabled = count == 0
            if (count == 0) binding.tiQty.error = getString(R.string.empty_qty)
        }

        binding.tiDescription.editText?.doOnTextChanged { _, _, _, _ ->
            val count = binding.tiDescription.editText!!.text.length
            binding.tiDescription.isErrorEnabled = count == 0
            if (count == 0) binding.tiDescription.error = getString(R.string.empty_description)
        }

        binding.tvAdd.setOnClickListener { validateAddProduct() }
        binding.close.setOnClickListener { dismiss() }
        binding.btnBulkAdd.setOnClickListener { 
            excelPicker.launch(arrayOf(
                "application/vnd.ms-excel", 
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                "application/octet-stream"
            ))
        }
    }

    private val excelPicker = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let {
            lifecycleScope.launch(Dispatchers.IO) {
                try {
                    val inputStream = requireContext().contentResolver.openInputStream(uri)
                    if (inputStream != null) {
                        val bufferedInputStream = java.io.BufferedInputStream(inputStream)
                        parseExcelFile(bufferedInputStream)
                    }
                } catch (e: Exception) {
                    withContext(Dispatchers.Main) {
                        context?.showToast("Gagal membuka file")
                    }
                }
            }
        }
    }

    private suspend fun parseExcelFile(inputStream: InputStream) {
        withContext(Dispatchers.Main) {
            binding.layoutLoading.visibility = View.VISIBLE
            binding.progressBar.isIndeterminate = false
            binding.tvProgressText.text = "Menganalisis file..."
        }

        try {
            val workbook = WorkbookFactory.create(inputStream)
            val sheet = workbook.getSheetAt(0)
            val productList = mutableListOf<ShoppingItem>()
            val totalRows = sheet.lastRowNum

            for (i in 1..totalRows) {
                val row = sheet.getRow(i) ?: continue
                
                // Update Progress
                val progress = ((i.toFloat() / totalRows.toFloat()) * 100).toInt()
                withContext(Dispatchers.Main) {
                    binding.progressBar.progress = progress
                    binding.tvProgressPercentage.text = "$progress%"
                }

                // Fungsi pembantu untuk mengambil data teks secara aman dari tipe sel apapun
                val name = try { 
                    val cell = row.getCell(0)
                    if (cell?.cellType == org.apache.poi.ss.usermodel.CellType.NUMERIC) 
                        cell.numericCellValue.toLong().toString() 
                    else cell?.toString() ?: ""
                } catch (e: Exception) { "" }

                val category = row.getCell(1)?.toString() ?: "Lainnya"

                // Fungsi pembantu untuk mengambil angka secara aman
                val price = try {
                    val cell = row.getCell(2)
                    when (cell?.cellType) {
                        org.apache.poi.ss.usermodel.CellType.NUMERIC -> cell.numericCellValue
                        org.apache.poi.ss.usermodel.CellType.STRING -> cell.stringCellValue.toDoubleOrNull() ?: 0.0
                        else -> 0.0
                    }
                } catch (e: Exception) { 0.0 }

                val qty = try {
                    val cell = row.getCell(3)
                    when (cell?.cellType) {
                        org.apache.poi.ss.usermodel.CellType.NUMERIC -> cell.numericCellValue.toInt()
                        org.apache.poi.ss.usermodel.CellType.STRING -> cell.stringCellValue.toIntOrNull() ?: 0
                        else -> 0
                    }
                } catch (e: Exception) { 0 }

                val desc = row.getCell(4)?.toString() ?: ""

                if (name.isNotEmpty()) {
                    productList.add(
                        ShoppingItem(
                            name = name,
                            price = price,
                            image = "", 
                            description = desc,
                            quantity = qty,
                            category = category
                        )
                    )
                }
            }

            inputStream.close() 

            withContext(Dispatchers.Main) {
                if (productList.isNotEmpty()) {
                    binding.tvProgressText.text = "Menyimpan ke database..."
                    viewModel.insertAll(productList)
                    context?.showToast("Berhasil mengimpor ${productList.size} produk!")
                    dismiss()
                } else {
                    binding.layoutLoading.visibility = View.GONE
                    context?.showToast("Format file tidak sesuai atau data kosong")
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            withContext(Dispatchers.Main) {
                binding.layoutLoading.visibility = View.GONE
                context?.showToast("Gagal membaca file: Pastikan format .xlsx benar")
            }
        }
    }

    private fun setupCategorySpinner() {
        val categories = arrayOf(
            "Seafood Utama",
            "Menu Pelengkap",
            "Minuman Segar",
            "Barista Corner",
            "Cemilan",
            "Dessert",
            "Paket Spesial"
        )
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, categories)
        binding.acCategory.setAdapter(adapter)
    }

    private fun validateAddProduct() {
        when {
            (imageBase64.isNullOrEmpty()) -> {
                context?.showToast("Empty Image")
            }
            binding.tiProductName.editText?.text!!.isEmpty() -> {
                binding.tiProductName.isErrorEnabled = true
                binding.tiProductName.error = getString(R.string.empty_product_name)
            }
            binding.tiPrice.editText?.text!!.isEmpty() -> {
                binding.tiPrice.isErrorEnabled = true
                binding.tiPrice.error = getString(R.string.empty_price)
            }
            binding.tiQty.editText?.text!!.isEmpty() -> {
                binding.tiQty.isErrorEnabled = true
                binding.tiQty.error = getString(R.string.empty_qty)
            }
            binding.tiDescription.editText?.text!!.isEmpty() -> {
                binding.tiDescription.isErrorEnabled = true
                binding.tiDescription.error = getString(R.string.empty_description)
            }
            binding.acCategory.text.isEmpty() -> {
                binding.tiCategory.error = "Pilih kategori"
            }
            else -> {
                val name = binding.tiProductName.editText?.text?.trim().toString()
                val price = binding.tiPrice.editText?.text?.trim().toString().toDouble()
                val qty = binding.tiQty.editText?.text?.trim().toString().toInt()
                val description = binding.tiDescription.editText?.text?.trim().toString()
                val category = binding.acCategory.text.toString()
                val item = ShoppingItem(
                    name = name, 
                    price = price, 
                    image = imageBase64?:"", 
                    description = description, 
                    quantity = qty,
                    category = category
                )
                onCallback?.addShopping(item)
                dismiss()
            }
        }
    }


    override fun onStart() {
        super.onStart()
        dialog?.let { dialog ->
            val bottomSheet = dialog.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)
            bottomSheet?.layoutParams?.height = ViewGroup.LayoutParams.MATCH_PARENT
            val behavior = BottomSheetBehavior.from(bottomSheet!!)
            behavior.state = BottomSheetBehavior.STATE_EXPANDED
            behavior.isDraggable = false // Matikan swipe jika perlu fullscreen tanpa geser
        }
    }




    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

}