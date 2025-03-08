package com.tian.ppob.base

import android.view.ViewGroup
import androidx.databinding.ViewDataBinding
import androidx.recyclerview.widget.RecyclerView

abstract class BaseAdapter<T, VH : ViewDataBinding> : RecyclerView.Adapter<BaseAdapter.ViewHolder<VH>>() {

    protected val currentList = ArrayList<T>()
    fun getList() : List<T> = currentList

    open fun submitList(list: List<T>?) {
        if (list != null) {
            currentList.clear()
            currentList.addAll(list)
            notifyDataSetChanged()
        }
    }


    open fun getItem(position: Int) : T = currentList[position]

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder<VH> {
        return ViewHolder(createdBinding(parent, viewType))
    }


    override fun onBindViewHolder(holder: ViewHolder<VH>, position: Int) {
        val binding = holder.binding
        val item = getItem(position)
        bind(binding, item)
        bindHolder(holder, position)
        holder.binding.executePendingBindings()
    }

    override fun getItemCount(): Int = currentList.size

    open fun bind(binding: VH, item: T) {}
    open fun bindHolder(holder: ViewHolder<VH>, position: Int) {}

    abstract fun createdBinding(parent: ViewGroup, viewType: Int) : VH

    class ViewHolder<out T : ViewDataBinding>(val binding: T) : RecyclerView.ViewHolder(binding.root)
}