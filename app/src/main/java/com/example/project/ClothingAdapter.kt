package com.example.project

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import com.example.project.databinding.ItemClothingBinding

class ClothingAdapter(
    private var items: List<ClothingItem>,
    private val onSelectionChanged: () -> Unit,
    private val onItemClick: (ClothingItem) -> Unit
) : RecyclerView.Adapter<ClothingAdapter.ViewHolder>() {

    private val selectedItems = mutableSetOf<ClothingItem>()
    var isSelectionMode = false
        set(value) {
            field = value
            if (!value) selectedItems.clear()
            notifyDataSetChanged()
        }

    class ViewHolder(val binding: ItemClothingBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemClothingBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        holder.binding.tvItemName.text = item.name
        holder.binding.tvItemDetails.text = "${item.category} • ${item.color} • ${item.size}"

        // Показываем чекбокс только в режиме выбора
        holder.binding.cbSelect.isVisible = isSelectionMode

        // Отключаем слушатель перед установкой состояния
        holder.binding.cbSelect.setOnCheckedChangeListener(null)
        holder.binding.cbSelect.isChecked = selectedItems.contains(item)

        holder.binding.cbSelect.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) selectedItems.add(item) else selectedItems.remove(item)
            onSelectionChanged()
        }

        // Обработка клика по самой карточке
        holder.itemView.setOnClickListener {
            onItemClick(item)
        }
    }

    override fun getItemCount() = items.size

    fun updateList(newItems: List<ClothingItem>) {
        items = newItems
        selectedItems.retainAll(newItems.toSet())
        notifyDataSetChanged()
    }

    fun getSelectedItems(): List<ClothingItem> = selectedItems.toList()
}