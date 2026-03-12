package com.wordcapture

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class CaptureActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val action = intent?.action

        if (action == Intent.ACTION_PROCESS_TEXT) {
            val text = intent?.getCharSequenceExtra(Intent.EXTRA_PROCESS_TEXT)?.toString()

            if (!text.isNullOrBlank()) {
                val trimmed = text.trim()

                try {
                    val databaseHelper = DatabaseHelper(this)
                    val capture = Capture(word = trimmed)
                    databaseHelper.insertCapture(capture)

                    Toast.makeText(this, "Captured: ${capture.word}", Toast.LENGTH_SHORT).show()
                } catch (err: Exception) {
                    Log.e("CaptureActivity", "Failed to save word ${trimmed}", err)
                    val message =
                        if (err.message?.contains("Duplicate") == true) {
                            "Word was already captured"
                        } else {
                            "Failed to save: ${err.message}"
                        }
                    Toast.makeText(this, message, Toast.LENGTH_LONG).show()
                }
            } else {
                Toast.makeText(this, "No text selected", Toast.LENGTH_SHORT).show()
            }
        }

        finish()
    }
}
