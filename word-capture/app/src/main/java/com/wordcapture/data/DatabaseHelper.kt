package com.wordcapture.data

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import java.io.File

/**
 * SQLite database helper for storing captured words. Database location:
 * /storage/emulated/0/Documents/WordCapture/captures.db
 */
class DatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

  companion object {
    private const val DATABASE_NAME = "captures.db"
    private const val DATABASE_VERSION = 1
    private const val TABLE_CAPTURES = "captures"

    private const val COLUMN_ID = "id"
    private const val COLUMN_WORD = "word"
    private const val COLUMN_CAPTURED_AT = "captured_at"
    private const val COLUMN_PROCESSED = "processed"
  }

  init {
    // Ensure the database directory exists
    val dbDir = File(DATABASE_NAME).parentFile
    dbDir?.mkdirs()
  }

  override fun onCreate(db: SQLiteDatabase) {
    val createTable =
        """
            CREATE TABLE $TABLE_CAPTURES (
                $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_WORD TEXT NOT NULL,
                $COLUMN_CAPTURED_AT INTEGER NOT NULL,
                $COLUMN_PROCESSED INTEGER DEFAULT 0
            )
        """
            .trimIndent()
    db.execSQL(createTable)

    // Index for sorting by date (newest first)
    db.execSQL("CREATE INDEX idx_captured_at ON $TABLE_CAPTURES($COLUMN_CAPTURED_AT DESC)")
    // Index for filtering unprocessed
    db.execSQL("CREATE INDEX idx_processed ON $TABLE_CAPTURES($COLUMN_PROCESSED)")
  }

  override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
    db.execSQL("DROP TABLE IF EXISTS $TABLE_CAPTURES")
    onCreate(db)
  }

  /** Insert a new capture into the database. */
  fun insertCapture(capture: Capture): Long {
    val db = writableDatabase
    val values =
        ContentValues().apply {
          put(COLUMN_WORD, capture.word)
          put(COLUMN_CAPTURED_AT, capture.capturedAt)
          put(COLUMN_PROCESSED, if (capture.processed) 1 else 0)
        }
    return db.insert(TABLE_CAPTURES, null, values)
  }

  /** Get all captures ordered by newest first. */
  fun getAllCaptures(): List<Capture> {
    val db = readableDatabase
    val cursor: Cursor =
        db.query(TABLE_CAPTURES, null, null, null, null, null, "$COLUMN_CAPTURED_AT DESC")

    return cursor.use {
      val list = mutableListOf<Capture>()
      while (it.moveToNext()) {
        list.add(cursorToCapture(it))
      }
      list
    }
  }

  /** Get only unprocessed captures. */
  fun getUnprocessedCaptures(): List<Capture> {
    val db = readableDatabase
    val cursor: Cursor =
        db.query(
            TABLE_CAPTURES,
            null,
            "$COLUMN_PROCESSED = ?",
            arrayOf("0"),
            null,
            null,
            "$COLUMN_CAPTURED_AT DESC")

    return cursor.use {
      val list = mutableListOf<Capture>()
      while (it.moveToNext()) {
        list.add(cursorToCapture(it))
      }
      list
    }
  }

  /** Mark captures as processed by their IDs. */
  fun markAsProcessed(ids: List<Long>) {
    if (ids.isEmpty()) return

    val db = writableDatabase
    val placeholders = ids.joinToString(",") { "?" }
    val args = ids.map { it.toString() }.toTypedArray()
    db.execSQL(
        "UPDATE $TABLE_CAPTURES SET $COLUMN_PROCESSED = 1 WHERE $COLUMN_ID IN ($placeholders)",
        args)
  }

  /** Delete captures by their IDs. */
  fun deleteCaptures(ids: List<Long>) {
    if (ids.isEmpty()) return

    val db = writableDatabase
    val placeholders = ids.joinToString(",") { "?" }
    val args = ids.map { it.toString() }.toTypedArray()
    db.execSQL("DELETE FROM $TABLE_CAPTURES WHERE $COLUMN_ID IN ($placeholders)", args)
  }

  private fun cursorToCapture(cursor: Cursor): Capture {
    return Capture(
        id = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_ID)),
        word = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_WORD)),
        capturedAt = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_CAPTURED_AT)),
        processed = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_PROCESSED)) == 1)
  }
}
