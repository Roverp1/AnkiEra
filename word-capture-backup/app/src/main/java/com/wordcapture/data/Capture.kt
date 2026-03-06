package com.wordcapture.data

/**
 * Represents a captured word in the database.
 */
data class Capture(
    val id: Long = 0,
    val word: String,
    val capturedAt: Long = System.currentTimeMillis(),
    val processed: Boolean = false
)
