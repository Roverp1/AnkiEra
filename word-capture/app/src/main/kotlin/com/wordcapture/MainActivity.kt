package com.wordcapture

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstance: Bundle?) {
        super.onCreate(savedInstance)

        val textView = TextView(this)

        val db = DatabaseHelper(this)
        val captures = db.getAllCaptures()

        val text =
            if (captures.size <= 0) {
                "No captures yet.\n\nSelect text in any app and choose 'Capture Word' from the menu."
            } else {
                captures.joinToString("\n\n") { capture ->
                    if (capture.definition != null) {
                        "${capture.word}\n -> ${capture.definition}"
                    } else {
                        capture.word
                    }
                }
            }

        textView.text = text

        setContentView(textView)
    }
}
