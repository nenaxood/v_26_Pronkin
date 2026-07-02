package com.example.coffeeapp.db

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.coffeeapp.model.NewsItem

/**
 * Хранилище данных приложения:
 *  - users: логин/пароль для экрана "Access manager" (регистрация и вход);
 *  - news: новости, которые показываются на экране "News".
 */
class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DB_NAME, null, DB_VERSION) {

    companion object {
        private const val DB_NAME = "coffee_app.db"
        private const val DB_VERSION = 1

        const val TABLE_USERS = "users"
        const val TABLE_NEWS = "news"
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE $TABLE_USERS (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "username TEXT UNIQUE NOT NULL, " +
                "password TEXT NOT NULL)"
        )

        db.execSQL(
            "CREATE TABLE $TABLE_NEWS (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "title TEXT NOT NULL, " +
                "description TEXT NOT NULL, " +
                "category TEXT NOT NULL)"
        )

        seedNews(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_USERS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_NEWS")
        onCreate(db)
    }

    /** Начальные данные для экрана новостей — как на макете. */
    private fun seedNews(db: SQLiteDatabase) {
        val coffee = ContentValues().apply {
            put("title", "Горячий напиток")
            put("description", "Горячий напиток с терпким вкусом и сложным послевкусием.")
            put("category", "каталог — напитки")
        }
        db.insert(TABLE_NEWS, null, coffee)

        val pastry = ContentValues().apply {
            put("title", "Свежая выпечка")
            put("description", "Не время мять выпечку")
            put("category", "каталог — выпечка")
        }
        db.insert(TABLE_NEWS, null, pastry)
    }

    /** Добавляет нового пользователя. Возвращает false, если логин уже занят. */
    fun registerUser(username: String, password: String): Boolean {
        val db = writableDatabase
        val values = ContentValues().apply {
            put("username", username)
            put("password", password)
        }
        val result = db.insert(TABLE_USERS, null, values)
        return result != -1L
    }

    /** Проверяет логин/пароль в базе данных. */
    fun checkUser(username: String, password: String): Boolean {
        val db = readableDatabase
        val cursor = db.query(
            TABLE_USERS, arrayOf("id"),
            "username = ? AND password = ?",
            arrayOf(username, password),
            null, null, null
        )
        val exists = cursor.count > 0
        cursor.close()
        return exists
    }

    /** Достаёт все новости из базы данных для показа в приложении. */
    fun getAllNews(): List<NewsItem> {
        val list = mutableListOf<NewsItem>()
        val db = readableDatabase
        val cursor = db.query(TABLE_NEWS, null, null, null, null, null, "id ASC")
        while (cursor.moveToNext()) {
            list.add(
                NewsItem(
                    id = cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                    title = cursor.getString(cursor.getColumnIndexOrThrow("title")),
                    description = cursor.getString(cursor.getColumnIndexOrThrow("description")),
                    category = cursor.getString(cursor.getColumnIndexOrThrow("category"))
                )
            )
        }
        cursor.close()
        return list
    }
}
