package com.wordcapture

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.os.Environment
import androidx.core.database.getStringOrNull
import java.io.File

class DatabaseHelper(private val context: Context) {
    private val dbDir = File(Environment.getExternalStorageDirectory(), "Documents/WordCapture")
    private val dbFile: File = File(dbDir, "captures.db")
    private val db: SQLiteDatabase by lazy {
        dbDir.mkdirs()
        SQLiteDatabase.openOrCreateDatabase(dbFile, null)
    }

    init {

        val createTable =
            """
            CREATE TABLE IF NOT EXISTS captures (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                word TEXT NOT NULL,
                definition TEXT,
                timestamp INTEGER NOT NULL DEFAULT (CAST(strftime('%s', 'now') AS INTEGER))
            )
        """
                .trimIndent()

        this.db.execSQL(createTable)
    }

    fun insertCapture(capture: Capture): Long {
        if (this.captureExists(capture.word, capture.definition)) {
            throw Error("Duplicate entry: word with such definition already exists")
        }

        val values =
            ContentValues().apply {
                put("word", capture.word)
                put("definition", capture.definition)
                put("timestamp", capture.timestamp)
            }

        val id = this.db.insert("captures", null, values)

        return id
    }

    fun getAllCaptures(): List<Capture> {
        val captures = mutableListOf<Capture>()
        val cursor = db.query("captures", null, null, null, null, null, "timestamp DESC")

        cursor.use {
            while (it.moveToNext()) {
                val capture = cursorToCapture(it)
                captures.add(capture)
            }
        }

        return captures
    }

    private fun captureExists(word: String, definition: String?): Boolean {
        val cursor: Cursor =
            if (definition == null) {
                db.rawQuery(
                    "SELECT 1 FROM captures WHERE word = ? AND definition IS NULL LIMIT 1",
                    arrayOf(word))
            } else {
                db.rawQuery(
                    "SELECT 1 FROM captures WHERE word = ? AND definition = ? LIMIT 1",
                    arrayOf(word, definition))
            }

        return cursor.use { it.count > 0 }
    }

    private fun cursorToCapture(cursor: Cursor): Capture {
        val id = cursor.getLong(cursor.getColumnIndexOrThrow("id"))
        val word = cursor.getString(cursor.getColumnIndexOrThrow("word"))
        val definition = cursor.getStringOrNull(cursor.getColumnIndexOrThrow("definition"))
        val timestamp = cursor.getLong(cursor.getColumnIndexOrThrow("timestamp"))

        return Capture(id = id, word = word, definition = definition, timestamp = timestamp)
    }
}
