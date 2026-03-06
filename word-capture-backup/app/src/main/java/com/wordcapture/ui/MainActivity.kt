package com.wordcapture.ui

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.TextInputEditText
import com.wordcapture.R
import com.wordcapture.WordCaptureApp
import com.wordcapture.data.Capture
import com.wordcapture.databinding.ActivityMainBinding
import com.wordcapture.ui.adapter.CaptureAdapter

/**
 * Main activity displaying list of captured words.
 * Supports:
 * - View all captured words
 * - Add word manually via FAB
 * - Swipe to delete
 * - Long-press for multi-select delete
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: CaptureAdapter
    private val db by lazy { WordCaptureApp.instance.databaseHelper }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        setupRecyclerView()
        setupFab()
        loadCaptures()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
    }

    private fun setupRecyclerView() {
        adapter = CaptureAdapter(
            onItemClick = { capture ->
                // Single click - could show details or edit in future
            },
            onItemLongClick = { capture ->
                // Long press handled in adapter for selection mode
            }
        )

        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = adapter

        // Swipe to delete
        val swipeHandler = object : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT) {
            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean = false

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.adapterPosition
                val capture = adapter.currentList[position]
                deleteCaptures(listOf(capture.id))
                showUndoSnackbar(capture)
            }
        }
        ItemTouchHelper(swipeHandler).attachToRecyclerView(binding.recyclerView)

        // Selection mode toolbar
        adapter.registerAdapterDataObserver(object : RecyclerView.AdapterDataObserver() {
            override fun onChanged() {
                updateSelectionMode()
            }

            private fun updateSelectionMode() {
                if (adapter.isSelectionMode) {
                    binding.toolbar.title = "${adapter.getSelectedIds().size} selected"
                    binding.toolbar.setNavigationIcon(R.drawable.ic_close)
                    binding.toolbar.setNavigationOnClickListener {
                        adapter.clearSelection()
                    }
                    binding.fab.hide()
                } else {
                    binding.toolbar.title = getString(R.string.app_name)
                    binding.toolbar.navigationIcon = null
                    binding.toolbar.setNavigationOnClickListener(null)
                    binding.fab.show()
                }
            }
        })
    }

    private fun setupFab() {
        binding.fab.setOnClickListener {
            showAddWordDialog()
        }
    }

    private fun showAddWordDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_add_word, null)
        val editText = dialogView.findViewById<TextInputEditText>(R.id.editWord)

        AlertDialog.Builder(this)
            .setTitle(R.string.add_word)
            .setView(dialogView)
            .setPositiveButton(R.string.save) { _, _ ->
                val word = editText.text?.toString()?.trim()
                if (!word.isNullOrBlank()) {
                    addWord(word)
                }
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun addWord(word: String) {
        val capture = Capture(word = word)
        db.insertCapture(capture)
        loadCaptures()
    }

    private fun deleteCaptures(ids: List<Long>) {
        db.deleteCaptures(ids)
        loadCaptures()
    }

    private fun showUndoSnackbar(capture: Capture) {
        Snackbar.make(binding.root, "Deleted: ${capture.word}", Snackbar.LENGTH_LONG)
            .setAction("UNDO") {
                // Re-insert the captured word
                db.insertCapture(capture)
                loadCaptures()
            }
            .show()
    }

    private fun loadCaptures() {
        val captures = db.getAllCaptures()
        adapter.submitList(captures)
        updateEmptyState(captures.isEmpty())
    }

    private fun updateEmptyState(isEmpty: Boolean) {
        binding.emptyView.visibility = if (isEmpty) View.VISIBLE else View.GONE
        binding.recyclerView.visibility = if (isEmpty) View.GONE else View.VISIBLE
    }

    fun onDeleteSelectedClick(view: View) {
        val selectedIds = adapter.getSelectedIds()
        if (selectedIds.isNotEmpty()) {
            AlertDialog.Builder(this)
                .setTitle(R.string.delete_selected)
                .setMessage(getString(R.string.delete_confirmation, selectedIds.size))
                .setPositiveButton(R.string.delete) { _, _ ->
                    deleteCaptures(selectedIds)
                    adapter.clearSelection()
                }
                .setNegativeButton(R.string.cancel) { _, _ ->
                    adapter.clearSelection()
                }
                .show()
        }
    }
}
