package com.wordcapture

import android.app.Application
import com.wordcapture.data.DatabaseHelper

/** Application class for WordCapture. Provides singleton access to the database. */
class WordCaptureApp : Application() {

  lateinit var databaseHelper: DatabaseHelper
    private set

  override fun onCreate() {
    super.onCreate()
    instance = this
    databaseHelper = DatabaseHelper(this)
  }

  companion object {
    lateinit var instance: WordCaptureApp
      private set
  }
}
