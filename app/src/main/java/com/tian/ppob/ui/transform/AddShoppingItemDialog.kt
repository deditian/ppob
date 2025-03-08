package com.tian.ppob.ui.transform

import android.graphics.BitmapFactory
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.FragmentManager
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.tian.ppob.data.db.entities.ShoppingItem
import com.tian.ppob.databinding.DialogAddShoppingItemBinding
import com.tian.ppob.utils.ImageHelper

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

        binding.imgPictureProduct.setOnClickListener { newPhotoPiker.launch("image/*") }



        binding.tvAdd.setOnClickListener {
            val name = binding.tiProductName.editText?.text?.trim().toString()
            val price = binding.tiPrice.editText?.text?.trim().toString().toDouble()
            val qty = binding.tiQty.editText?.text?.trim().toString().toInt()
            val description = binding.tiDescription.editText?.text?.trim().toString()
            val item = ShoppingItem(name = name, price = price, image = imageBase64!!, description = description, quantity = qty)
            onCallback?.addShopping(item)
            dismiss()
        }

        binding.close.setOnClickListener { dismiss() }

        binding.btnBulkAdd.setOnClickListener { }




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