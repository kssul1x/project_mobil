package com.example.project

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.project.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private var _binding: ActivityMainBinding? = null
    private val binding get() = _binding!!

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var adapter: ClothingAdapter
    private var allItems: List<ClothingItem> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dbHelper = DatabaseHelper(this)

        adapter = ClothingAdapter(
            items = emptyList(),
            onSelectionChanged = {
                binding.btnDeleteSelected.isVisible = adapter.getSelectedItems().isNotEmpty()
            },
            onItemClick = { item ->
                if (!adapter.isSelectionMode) {
                    // Если мы НЕ в режиме удаления, открываем экран деталей
                    val intent = Intent(this, DetailActivity::class.java).apply {
                        putExtra("EXTRA_NAME", item.name)
                        putExtra("EXTRA_CATEGORY", item.category)
                        putExtra("EXTRA_COLOR", item.color)
                        putExtra("EXTRA_SIZE", item.size)
                        putExtra("EXTRA_MATERIAL", item.material)
                        putExtra("EXTRA_IMAGE", item.imageUri)
                    }
                    startActivity(intent)
                }
            }
        )

        binding.rvWardrobe.layoutManager = LinearLayoutManager(this)
        binding.rvWardrobe.adapter = adapter

        binding.btnAuthor.setOnClickListener {
            startActivity(Intent(this, AuthorActivity::class.java))
        }

        binding.btnAddItem.setOnClickListener {
            startActivity(Intent(this, AddItemActivity::class.java))
        }

        // Кнопка "Выбрать" / "Отмена"
        binding.tvSelectMode.setOnClickListener {
            val newMode = !adapter.isSelectionMode
            adapter.isSelectionMode = newMode

            if (newMode) {
                binding.tvSelectMode.text = "Отмена"
                binding.btnDeleteSelected.isVisible = false
            } else {
                binding.tvSelectMode.text = "Выбрать"
                binding.btnDeleteSelected.isVisible = false
            }
        }

        binding.btnDeleteSelected.setOnClickListener {
            val selected = adapter.getSelectedItems()
            if (selected.isNotEmpty()) {
                showDeleteConfirmation(selected)
            }
        }

        // поиск
        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filter(s.toString())
            }
            override fun afterTextChanged(s: Editable?) {}
        })
        binding.btnGenerator.setOnClickListener {
            startActivity(Intent(this, GeneratorActivity::class.java))
        }
    }

    private fun filter(text: String) {
        val filteredList = allItems.filter {
            it.name.contains(text, ignoreCase = true) ||
                    it.color.contains(text, ignoreCase = true) ||
                    it.category.contains(text, ignoreCase = true)
        }
        adapter.updateList(filteredList)
        binding.btnDeleteSelected.isVisible = adapter.getSelectedItems().isNotEmpty()
    }

    private fun showDeleteConfirmation(itemsToDelete: List<ClothingItem>) {
        AlertDialog.Builder(this)
            .setTitle("Удаление")
            .setMessage("Вы уверены, что хотите удалить ${itemsToDelete.size} вещ(ь/и)?")
            .setPositiveButton("Удалить") { _, _ ->
                itemsToDelete.forEach { dbHelper.deleteClothing(it.id) }
                Toast.makeText(this, "Удалено", Toast.LENGTH_SHORT).show()


                adapter.isSelectionMode = false
                binding.tvSelectMode.text = "Выбрать"
                binding.btnDeleteSelected.isVisible = false

                loadItems()
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    override fun onResume() {
        super.onResume()
        loadItems()
    }

    private fun loadItems() {
        allItems = dbHelper.getAllClothing()
        adapter.updateList(allItems)
        binding.etSearch.text.clear()
        binding.btnDeleteSelected.isVisible = false
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }
}