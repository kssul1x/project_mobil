package com.example.project

import android.net.Uri
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import com.example.project.databinding.ActivityAddItemBinding
import java.io.File
import java.io.FileOutputStream

class AddItemActivity : AppCompatActivity() {

    private var _binding: ActivityAddItemBinding? = null
    private val binding get() = _binding!!

    private lateinit var dbHelper: DatabaseHelper
    private var selectedImageUri: String = ""

    // Лаунчер выбора фото
    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            // ВОТ ТУТ МЫ КОПИРУЕМ ФОТО В ПАМЯТЬ ПРИЛОЖЕНИЯ
            selectedImageUri = copyImageToInternalStorage(uri)

            // Показываем превью (преобразуем путь обратно в Uri для отображения)
            binding.ivPreview.setImageURI(Uri.parse(selectedImageUri))
            binding.ivPreview.isVisible = true
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _binding = ActivityAddItemBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dbHelper = DatabaseHelper(this)

        val categories = arrayOf("Верх", "Низ", "Обувь", "Аксессуар")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, categories)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerCategory.adapter = adapter

        binding.btnPickImage.setOnClickListener {
            pickImageLauncher.launch("image/*")
        }

        binding.btnSave.setOnClickListener {
            val name = binding.etName.text.toString().trim()
            val category = binding.spinnerCategory.selectedItem.toString()
            val color = binding.etColor.text.toString().trim()
            val size = binding.etSize.text.toString().trim()
            val material = binding.etMaterial.text.toString().trim()

            if (name.isEmpty() || color.isEmpty()) {
                Toast.makeText(this, "Введите название и цвет!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            try {
                dbHelper.addClothing(name, category, color, selectedImageUri, size, material)
                Toast.makeText(this, "Вещь добавлена!", Toast.LENGTH_SHORT).show()
                finish()
            } catch (e: Exception) {
                Toast.makeText(this, "Ошибка: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    // НОВАЯ ФУНКЦИЯ: Копируем файл из галереи в папку приложения
    private fun copyImageToInternalStorage(sourceUri: Uri): String {
        val inputStream = contentResolver.openInputStream(sourceUri)
        val fileName = "img_${System.currentTimeMillis()}.jpg"
        val file = File(filesDir, fileName)
        val outputStream = FileOutputStream(file)

        inputStream?.use { input ->
            outputStream.use { output ->
                input.copyTo(output)
            }
        }
        return file.absolutePath // Возвращаем постоянный путь к файлу
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }
}