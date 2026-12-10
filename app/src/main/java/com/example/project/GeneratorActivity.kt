package com.example.project

import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import com.example.project.databinding.ActivityGeneratorBinding

class GeneratorActivity : AppCompatActivity() {

    private var _binding: ActivityGeneratorBinding? = null
    private val binding get() = _binding!!

    private lateinit var dbHelper: DatabaseHelper
    private var allItems: List<ClothingItem> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _binding = ActivityGeneratorBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dbHelper = DatabaseHelper(this)
        allItems = dbHelper.getAllClothing()

        if (allItems.isEmpty()) {
            Toast.makeText(this, "Сначала добавьте вещи в гардероб!", Toast.LENGTH_LONG).show()
            finish()
            return
        }

        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.tvReset.setOnClickListener {
            clearImages()
        }

        binding.btnRandom.setOnClickListener {
            generateRandomOutfit()
        }

        binding.btnFix.setOnClickListener {
            showAllItemsDialog()
        }
    }

    // Функция очистки (возвращает серые квадраты)
    private fun clearImages() {
        val emptyDrawable = null
        binding.ivTop.setImageDrawable(emptyDrawable)
        binding.ivTop.setBackgroundColor(0xFFE0E0E0.toInt())

        binding.ivBottom.setImageDrawable(emptyDrawable)
        binding.ivBottom.setBackgroundColor(0xFFE0E0E0.toInt())

        binding.ivShoes.setImageDrawable(emptyDrawable)
        binding.ivShoes.setBackgroundColor(0xFFE0E0E0.toInt())

        binding.ivAccessory.setImageDrawable(emptyDrawable)
        binding.ivAccessory.setBackgroundColor(0xFFE0E0E0.toInt())
    }

    private fun generateRandomOutfit() {
        val tops = allItems.filter { it.category == "Верх" }
        val bottoms = allItems.filter { it.category == "Низ" }
        val shoes = allItems.filter { it.category == "Обувь" }
        val accessories = allItems.filter { it.category == "Аксессуар" }

        setImage(binding.ivTop, tops.randomOrNull())
        setImage(binding.ivBottom, bottoms.randomOrNull())
        setImage(binding.ivShoes, shoes.randomOrNull())
        setImage(binding.ivAccessory, accessories.randomOrNull())
    }

    private fun showAllItemsDialog() {
        val itemNames = allItems.map { "${it.name} (${it.category})" }.toTypedArray()

        AlertDialog.Builder(this)
            .setTitle("Какую вещь зафиксируем?")
            .setItems(itemNames) { _, which ->
                val fixedItem = allItems[which]
                applyFixedItem(fixedItem)
            }
            .show()
    }

    private fun applyFixedItem(fixedItem: ClothingItem) {
        generateRandomOutfit()

        when (fixedItem.category) {
            "Верх" -> setImage(binding.ivTop, fixedItem)
            "Низ" -> setImage(binding.ivBottom, fixedItem)
            "Обувь" -> setImage(binding.ivShoes, fixedItem)
            "Аксессуар" -> setImage(binding.ivAccessory, fixedItem)
            else -> Toast.makeText(this, "Неизвестная категория", Toast.LENGTH_SHORT).show()
        }
        Toast.makeText(this, "Образ собран вокруг: ${fixedItem.name}", Toast.LENGTH_SHORT).show()
    }

    private fun setImage(imageView: android.widget.ImageView, item: ClothingItem?) {
        if (item != null && item.imageUri.isNotEmpty()) {
            imageView.setImageURI(Uri.parse(item.imageUri))
            imageView.isVisible = true
        } else {
            imageView.setImageDrawable(null)
            imageView.setBackgroundColor(0xFFE0E0E0.toInt())
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }
}