package com.example.project

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "wardrobe.db"
        private const val DATABASE_VERSION = 2 // Увеличили версию для обновления

        const val TABLE_USERS = "users"
        const val COL_USER_ID = "id"
        const val COL_USER_LOGIN = "login"
        const val COL_USER_PASSWORD = "password"

        const val TABLE_ITEMS = "clothing_items"
        const val COL_ITEM_ID = "id"
        const val COL_ITEM_NAME = "name"
        const val COL_ITEM_CATEGORY = "category"
        const val COL_ITEM_COLOR = "color"
        const val COL_ITEM_IMAGE = "image_uri" // Новая колонка
        const val COL_ITEM_SIZE = "size"       // Новая колонка
        const val COL_ITEM_MATERIAL = "material" // Новая колонка
    }

    override fun onCreate(db: SQLiteDatabase?) {
        val createUsersTable = """
            CREATE TABLE $TABLE_USERS (
                $COL_USER_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_USER_LOGIN TEXT,
                $COL_USER_PASSWORD TEXT
            )
        """.trimIndent()

        val createItemsTable = """
            CREATE TABLE $TABLE_ITEMS (
                $COL_ITEM_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_ITEM_NAME TEXT,
                $COL_ITEM_CATEGORY TEXT,
                $COL_ITEM_COLOR TEXT,
                $COL_ITEM_IMAGE TEXT,
                $COL_ITEM_SIZE TEXT,
                $COL_ITEM_MATERIAL TEXT
            )
        """.trimIndent()

        db?.execSQL(createUsersTable)
        db?.execSQL(createItemsTable)
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_USERS")
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_ITEMS")
        onCreate(db)
    }

    fun registerUser(login: String, password: String): Boolean {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(COL_USER_LOGIN, login)
            put(COL_USER_PASSWORD, password)
        }
        return db.insert(TABLE_USERS, null, values) != -1L
    }

    fun checkUser(login: String, password: String): Boolean {
        val db = this.readableDatabase
        val cursor = db.query(TABLE_USERS, arrayOf(COL_USER_ID), "$COL_USER_LOGIN = ? AND $COL_USER_PASSWORD = ?", arrayOf(login, password), null, null, null)
        val exists = cursor.count > 0
        cursor.close()
        return exists
    }

    fun addClothing(name: String, category: String, color: String, imageUri: String, size: String, material: String) {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(COL_ITEM_NAME, name)
            put(COL_ITEM_CATEGORY, category)
            put(COL_ITEM_COLOR, color)
            put(COL_ITEM_IMAGE, imageUri)
            put(COL_ITEM_SIZE, size)
            put(COL_ITEM_MATERIAL, material)
        }
        db.insert(TABLE_ITEMS, null, values)
    }

    fun getAllClothing(): List<ClothingItem> {
        val itemList = mutableListOf<ClothingItem>()
        val db = this.readableDatabase
        val cursor = db.query(TABLE_ITEMS, null, null, null, null, null, null)

        if (cursor.moveToFirst()) {
            val idIndex = cursor.getColumnIndex(COL_ITEM_ID)
            val nameIndex = cursor.getColumnIndex(COL_ITEM_NAME)
            val categoryIndex = cursor.getColumnIndex(COL_ITEM_CATEGORY)
            val colorIndex = cursor.getColumnIndex(COL_ITEM_COLOR)
            val imageIndex = cursor.getColumnIndex(COL_ITEM_IMAGE)
            val sizeIndex = cursor.getColumnIndex(COL_ITEM_SIZE)
            val materialIndex = cursor.getColumnIndex(COL_ITEM_MATERIAL)

            do {
                val item = ClothingItem(
                    id = cursor.getInt(idIndex),
                    name = cursor.getString(nameIndex),
                    category = cursor.getString(categoryIndex),
                    color = cursor.getString(colorIndex),
                    imageUri = cursor.getString(imageIndex) ?: "",
                    size = cursor.getString(sizeIndex) ?: "",
                    material = cursor.getString(materialIndex) ?: ""
                )
                itemList.add(item)
            } while (cursor.moveToNext())
        }
        cursor.close()
        return itemList
    }

    fun deleteClothing(id: Int) {
        val db = this.writableDatabase
        db.delete(TABLE_ITEMS, "$COL_ITEM_ID = ?", arrayOf(id.toString()))
    }
}