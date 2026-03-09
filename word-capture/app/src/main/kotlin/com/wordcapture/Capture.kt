package com.wordcapture

data class Capture(
    val id: Long = 0,
    val word: String,
    val definition: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)
