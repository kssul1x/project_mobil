package com.example.project

import android.net.Uri
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import com.example.project.databinding.ActivityDetailBinding

class DetailActivity : AppCompatActivity() {

    private var _binding: ActivityDetailBinding? = null
    private val binding get() = _binding!!

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _binding = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Получаем данные, переданные из MainActivity
        val name = intent.getStringExtra("EXTRA_NAME")
        val category = intent.getStringExtra("EXTRA_CATEGORY")
        val color = intent.getStringExtra("EXTRA_COLOR")
        val size = intent.getStringExtra("EXTRA_SIZE")
        val material = intent.getStringExtra("EXTRA_MATERIAL")
        val imageUri = intent.getStringExtra("EXTRA_IMAGE")

        // Устанавливаем тексты
        binding.tvDetailName.text = name
        binding.tvDetailCategory.text = "Категория: $category"
        binding.tvDetailColor.text = "Цвет: $color"
        binding.tvDetailSize.text = "Размер: ${if (size.isNullOrEmpty()) "Не указан" else size}"
        binding.tvDetailMaterial.text = "Материал: ${if (material.isNullOrEmpty()) "Не указан" else material}"

        // Устанавливаем фото, если оно есть
        if (!imageUri.isNullOrEmpty()) {
            binding.ivDetailImage.setImageURI(Uri.parse(imageUri))
            binding.ivDetailImage.isVisible = true
        } else {
            binding.ivDetailImage.isVisible = false // Если фото нет, прячем картинку
        }

        binding.btnBackDetail.setOnClickListener {
            finish()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }
}