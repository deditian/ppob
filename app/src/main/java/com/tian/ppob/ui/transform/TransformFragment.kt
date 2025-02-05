package com.tian.ppob.ui.transform

import android.Manifest.permission.READ_EXTERNAL_STORAGE
import android.Manifest.permission.READ_MEDIA_IMAGES
import android.app.Dialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.res.ResourcesCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.tian.ppob.R
import com.tian.ppob.data.db.entities.ShoppingItem
import com.tian.ppob.data.viewModel.ShoppingViewModel
import com.tian.ppob.databinding.DialogResultBinding
import com.tian.ppob.databinding.FragmentTransformBinding
import com.tian.ppob.databinding.ItemTransformBinding
import com.tian.ppob.utils.ImageHelper
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch


@AndroidEntryPoint
class TransformFragment : Fragment() {

    private var _binding: FragmentTransformBinding? = null
    val viewModel : ShoppingViewModel by viewModels()

    private val binding get() = _binding!!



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




    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View { _binding = FragmentTransformBinding.inflate(inflater, container, false)
        val root: View = binding.root
        return root
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)


        val recyclerView = binding.recyclerviewTransform
        val adapter = TransformAdapter()
        recyclerView.adapter = adapter

        viewModel.getAllShoppingItem().observe(viewLifecycleOwner) { data->
            Log.e("TransformFragment", "onViewCreated: $data" )
            adapter.submitList(data)
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) { requestPermessionLauncher.launch(READ_MEDIA_IMAGES) }
        else { requestPermessionLauncher.launch(READ_EXTERNAL_STORAGE) }


        binding.fab?.setOnClickListener {
            AddShoppingItemBottomSheet.show(parentFragmentManager,  "add-shop", object : onCallbackAddShopping{
                override fun addShopping(product: ShoppingItem) {
                    viewModel.insert(product)
                    showAddDialog(product.name)
                }
            })
        }

    }



    fun showAddDialog(name: String){
        val progressDialog = Dialog(requireContext()).apply {
            requestWindowFeature(Window.FEATURE_NO_TITLE)
            val binding = DialogResultBinding.inflate(LayoutInflater.from(requireContext()))
            this.window?.setBackgroundDrawableResource(android.R.color.transparent)

            viewModel.getByNameProduct(name).observe(viewLifecycleOwner){ data->
                binding.tvTitle.text = data.name
                binding.tvDescription.text = "Berhasil ditambahkan"
            }

            setContentView(binding.root)
            setCancelable(false)
            this.window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        }
        try {
            if (!progressDialog.isShowing) progressDialog!!.show()
        } catch (e: Exception) {
            e.printStackTrace()
        }  finally {
            CoroutineScope(Dispatchers.Main).launch {
              delay(2000)
              progressDialog.dismiss()
            }

        }

    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    class TransformAdapter :
        ListAdapter<ShoppingItem, TransformViewHolder>(object : DiffUtil.ItemCallback<ShoppingItem>() {

            override fun areItemsTheSame(oldItem: ShoppingItem, newItem: ShoppingItem): Boolean =
                oldItem == newItem

            override fun areContentsTheSame(oldItem: ShoppingItem, newItem: ShoppingItem): Boolean =
                oldItem == newItem
        }) {

      /*  private val drawables = listOf(
            R.drawable.avatar_1,
            R.drawable.avatar_2,
            R.drawable.avatar_3,
            R.drawable.avatar_4,
            R.drawable.avatar_5,
            R.drawable.avatar_6,
            R.drawable.avatar_7,
            R.drawable.avatar_8,
            R.drawable.avatar_9,
            R.drawable.avatar_10,
            R.drawable.avatar_11,
            R.drawable.avatar_12,
            R.drawable.avatar_13,
            R.drawable.avatar_14,
            R.drawable.avatar_15,
            R.drawable.avatar_16,
        )*/

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TransformViewHolder {
            val binding = ItemTransformBinding.inflate(LayoutInflater.from(parent.context))
            return TransformViewHolder(binding)
        }

        override fun onBindViewHolder(holder: TransformViewHolder, position: Int) {
            val item = getItem(position)
            holder.textView.text = item.name

            val bitmap = ImageHelper.decodeImage(item.image)
            holder.imageView.setImageBitmap(bitmap)
        }
    }

    class TransformViewHolder(binding: ItemTransformBinding) :
        RecyclerView.ViewHolder(binding.root) {

        val imageView: ImageView = binding.imageViewItemTransform
        val textView: TextView = binding.textViewItemTransform
    }
}