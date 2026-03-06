package com.wordcapture.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.wordcapture.WordCaptureApp
import com.wordcapture.data.Capture

/**
 * Activity that handles incoming text from the text selection menu.
 * Registered for PROCESS_TEXT intent to appear in text selection toolbar.
 */
class CaptureActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        handleIntent()
        finish()
    }

    private fun handleIntent() {
        when (intent?.action) {
            Intent.ACTION_PROCESS_TEXT -> {
                // Main case: text selection menu
                val selectedText = intent.getCharSequenceExtra(Intent.EXTRA_PROCESS_TEXT)?.toString()
                if (!selectedText.isNullOrBlank()) {
                    saveWord(selectedText.trim())
                } else {
                    Toast.makeText(this, "No text selected", Toast.LENGTH_SHORT).show()
                }
            }
            Intent.ACTION_SEND -> {
                // Fallback: share intent (for apps that don't support PROCESS_TEXT)
                if (intent.type == "text/plain") {
                    val sharedText = intent.getStringExtra(Intent.EXTRA_TEXT)
                    if (!sharedText.isNullOrBlank()) {
                        saveWord(sharedText.trim())
                    } else {
                        Toast.makeText(this, "No text received", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            else -> {
                // Unknown intent - just finish
            }
        }
    }

    private fun saveWord(word: String) {
        // Limit word length to avoid database issues
        val trimmedWord = if (word.length > 500) word.take(500) else word

        val capture = Capture(word = trimmedWord)
        val db = WordCaptureApp.instance.databaseHelper
        db.insertCapture(capture)

        Toast.makeText(this, "Saved: $trimmedWord", Toast.LENGTH_SHORT).show()
    }
}
