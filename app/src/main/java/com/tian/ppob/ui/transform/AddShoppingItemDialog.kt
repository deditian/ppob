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
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.tian.ppob.R
import com.tian.ppob.data.db.entities.ShoppingItem
import com.tian.ppob.databinding.DialogAddShoppingItemBinding
import com.tian.ppob.utils.ImageHelper
import com.tian.ppob.utils.showToast

class AddShoppingItemBottomSheet : BottomSheetDialogFragment() {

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

            val inputStream = context?.contentResolver?.openInputStream(uri)
            val image = BitmapFactory.decodeStream(inputStream)
            imageBase64 = ImageHelper.encodeImage(image)
        } ?: run {

         }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
//        arguments?.getParcelable("CustomerInfo")
//        arguments?.getParcelable("NominalTopUp")

        setupCategorySpinner()

        binding.imgPictureProduct.setOnClickListener { newPhotoPiker.launch("image/*") }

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

        binding.btnBulkAdd.setOnClickListener { }




    }

    private fun setupCategorySpinner() {
        val categories = arrayOf(
            "Makanan (Seafood)",
            "Makanan (Non-Seafood)",
            "Minuman",
            "Coffee",
            "Float",
            "Milkshake",
            "Snack & Appetizer",
            "Dessert",
            "Paket Hemat"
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