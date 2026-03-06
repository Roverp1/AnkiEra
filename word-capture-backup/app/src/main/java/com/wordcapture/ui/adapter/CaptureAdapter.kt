package com.wordcapture.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.wordcapture.R
import com.wordcapture.data.Capture
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * RecyclerView adapter for displaying captured words. Supports selection mode for multi-select
 * delete.
 */
class CaptureAdapter(
    private val onItemClick: (Capture) -> Unit,
    private val onItemLongClick: (Capture) -> Unit
) : ListAdapter<Capture, CaptureAdapter.CaptureViewHolder>(CaptureDiffCallback()) {

    private val selectedIds = mutableSetOf<Long>()
    var isSelectionMode = false
        private set

    fun toggleSelection(capture: Capture) {
        if (selectedIds.contains(capture.id)) {
            selectedIds.remove(capture.id)
        } else {
            selectedIds.add(capture.id)
        }
        if (selectedIds.isEmpty()) {
            isSelectionMode = false
        }
        notifyDataSetChanged()
    }

    fun startSelectionMode() {
        isSelectionMode = true
        notifyDataSetChanged()
    }

    fun clearSelection() {
        selectedIds.clear()
        isSelectionMode = false
        notifyDataSetChanged()
    }

    fun getSelectedIds(): List<Long> = selectedIds.toList()

    fun isSelected(capture: Capture): Boolean = selectedIds.contains(capture.id)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CaptureViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_capture, parent, false)
        return CaptureViewHolder(view)
    }

    override fun onBindViewHolder(holder: CaptureViewHolder, position: Int) {
        val capture = getItem(position)
        holder.bind(capture, isSelectionMode && isSelected(capture))
    }

    inner class CaptureViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val wordText: TextView = itemView.findViewById(R.id.textWord)
        private val dateText: TextView = itemView.findViewById(R.id.textDate)
        private val checkBox: CheckBox = itemView.findViewById(R.id.checkbox)

        private val dateFormat = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault())

        fun bind(capture: Capture, isSelected: Boolean) {
            wordText.text = capture.word
            dateText.text = dateFormat.format(Date(capture.capturedAt))

            // Show checkbox in selection mode
            checkBox.visibility = if (isSelectionMode) View.VISIBLE else View.GONE
            checkBox.isChecked = isSelected

            itemView.setOnClickListener {
                if (isSelectionMode) {
                    toggleSelection(capture)
                } else {
                    onItemClick(capture)
                }
            }

            itemView.setOnLongClickListener {
                if (!isSelectionMode) {
                    startSelectionMode()
                    toggleSelection(capture)
                }
                onItemLongClick(capture)
                true
            }
        }
    }

    class CaptureDiffCallback : DiffUtil.ItemCallback<Capture>() {
        override fun areItemsTheSame(oldItem: Capture, newItem: Capture): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Capture, newItem: Capture): Boolean {
            return oldItem == newItem
        }
    }
}
