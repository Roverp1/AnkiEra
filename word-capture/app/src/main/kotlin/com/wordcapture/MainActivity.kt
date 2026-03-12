package com.wordcapture

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.Settings
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstance: Bundle?) {
        super.onCreate(savedInstance)

        val textView = TextView(this)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            if (!Environment.isExternalStorageManager()) {
                val intent = Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION)
                intent.data = Uri.parse("package:com.wordcapture")
                startActivity(intent)

                textView.text = "Please grant storage permission and restart the app."
                textView.textSize = 18f
                textView.setPadding(32, 32, 32, 32)
                setContentView(textView)
                return
            }
        }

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
        textView.textSize = 18f
        textView.setPadding(32, 32, 32, 32)

        setContentView(textView)
    }
}
