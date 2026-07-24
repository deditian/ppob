package com.tian.ppob.ui.tables

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.RecyclerView
import com.tian.ppob.R
import com.tian.ppob.base.BaseAdapter
import com.tian.ppob.data.db.entities.TableEntity
import com.tian.ppob.databinding.FragmentTablesBinding
import com.tian.ppob.databinding.ItemTableVisualBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class TablesFragment : Fragment() {

    private var _binding: FragmentTablesBinding? = null
    private val binding get() = _binding!!
    
    private val viewModel: TablesViewModel by viewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentTablesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        val adapter = TableVisualAdapter { table ->
            val options = when (table.status) {
                "AVAILABLE" -> arrayOf("Reservasi Meja", "Isi Meja Manual")
                "OCCUPIED" -> arrayOf("Kosongkan Meja")
                "RESERVED" -> arrayOf("Buka Reservasi (Tersedia)", "Mulai Pesanan (Terisi)")
                else -> arrayOf()
            }

            androidx.appcompat.app.AlertDialog.Builder(requireContext())
                .setTitle("Meja ${table.tableNumber}")
                .setItems(options) { _, which ->
                    when (options[which]) {
                        "Reservasi Meja" -> viewModel.updateTableStatus(table.tableNumber, "RESERVED")
                        "Isi Meja Manual" -> viewModel.updateTableStatus(table.tableNumber, "OCCUPIED")
                        "Kosongkan Meja" -> viewModel.updateTableStatus(table.tableNumber, "AVAILABLE")
                        "Buka Reservasi (Tersedia)" -> viewModel.updateTableStatus(table.tableNumber, "AVAILABLE")
                        "Mulai Pesanan (Terisi)" -> viewModel.updateTableStatus(table.tableNumber, "OCCUPIED")
                    }
                    Toast.makeText(context, "Status Meja ${table.tableNumber} diperbarui", Toast.LENGTH_SHORT).show()
                }
                .show()
        }
        binding.rvTables.adapter = adapter
        
        viewModel.allTables.observe(viewLifecycleOwner) { tables ->
            if (tables.isNullOrEmpty()) {
                binding.layoutEmptyTables.visibility = View.VISIBLE
                binding.rvTables.visibility = View.GONE
                viewModel.initDefaultTables()
            } else {
                binding.layoutEmptyTables.visibility = View.GONE
                binding.rvTables.visibility = View.VISIBLE
                adapter.submitList(tables)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    inner class TableVisualAdapter(private val onClick: (TableEntity) -> Unit) : 
        BaseAdapter<TableEntity, ItemTableVisualBinding>() {

        override fun createdBinding(parent: ViewGroup, viewType: Int) = 
            ItemTableVisualBinding.inflate(LayoutInflater.from(parent.context), parent, false)

        override fun bind(binding: ItemTableVisualBinding, item: TableEntity) {
            binding.tvTableNumber.text = item.tableNumber
            
            val (indicatorColor, bgColor) = when(item.status) {
                "OCCUPIED" -> Pair(R.color.error_active, R.color.error_inactive)
                "RESERVED" -> Pair(R.color.warning, R.color.warning_inactive)
                else -> Pair(R.color.success_active, R.color.white)
            }

            binding.indicatorStatus.backgroundTintList = ContextCompat.getColorStateList(
                binding.root.context, indicatorColor
            )
            
            binding.layoutContent.setBackgroundColor(
                ContextCompat.getColor(binding.root.context, bgColor)
            )

            binding.root.setOnClickListener { onClick(item) }
        }
    }
}
