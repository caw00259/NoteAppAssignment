package com.example.assignment_noteapp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class NoteAdapter(initialNotes: List<String>, private val onEdit: (String) -> Unit, private val onDelete: (String) -> Unit, private val onPin: (String) -> Unit, private val isPinned: (String) -> Boolean) : RecyclerView.Adapter<NoteAdapter.NoteViewHolder>() {
    private var notes: List<String> = initialNotes

    class NoteViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val noteText: TextView = itemView.findViewById(R.id.noteText)
        val editButton: Button = itemView.findViewById(R.id.editButton)
        val deleteButton: Button = itemView.findViewById(R.id.deleteButton)

        val pinButton: Button = itemView.findViewById(R.id.pinButton)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NoteViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.note_item, parent, false)

        return NoteViewHolder(view)
    }

    override fun onBindViewHolder(holder: NoteViewHolder, position: Int) {
        val note = notes[position]
        holder.noteText.text = note
        holder.editButton.setOnClickListener {
            onEdit(note)
        }
        holder.deleteButton.setOnClickListener {
            onDelete(note)
        }
        holder.pinButton.text = if (isPinned(note)) "Unpin" else "Pin"
        holder.pinButton.setOnClickListener {
            onPin(note)
        }
    }

    override fun getItemCount(): Int {
        return notes.size
    }

    fun updateNotes(newNotes: List<String>) {
        notes = newNotes
        notifyDataSetChanged()
    }
}