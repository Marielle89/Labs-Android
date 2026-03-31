package com.example.laba6

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DBHelper(context: Context) : SQLiteOpenHelper(context, "QRDatabase.db", null, 1) {
    override fun onCreate(db: SQLiteDatabase) {
        val createTable = "CREATE TABLE scans (id INTEGER PRIMARY KEY AUTOINCREMENT, text TEXT, date TEXT, is_created INTEGER)"
        db.execSQL(createTable)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS scans")
        onCreate(db)
    }

    fun insertScan(text: String, isCreated: Boolean) {
        val db = this.writableDatabase
        val values = ContentValues()
        val dateFormat = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
        val currentDate = dateFormat.format(Date())

        values.put("text", text)
        values.put("date", currentDate)
        values.put("is_created", if (isCreated) 1 else 0)

        db.insert("scans", null, values)
        db.close()
    }

    fun getAllScans(): List<QRRecord> {
        val list = mutableListOf<QRRecord>()
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT * FROM scans ORDER BY id DESC", null)

        if (cursor.moveToFirst()) {
            do {
                val id = cursor.getLong(cursor.getColumnIndexOrThrow("id"))
                val text = cursor.getString(cursor.getColumnIndexOrThrow("text"))
                val date = cursor.getString(cursor.getColumnIndexOrThrow("date"))
                val isCreated = cursor.getInt(cursor.getColumnIndexOrThrow("is_created")) == 1

                list.add(QRRecord(id, text, date, isCreated))
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return list
    }
}