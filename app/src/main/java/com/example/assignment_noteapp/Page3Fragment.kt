package com.example.assignment_noteapp

import androidx.appcompat.app.AlertDialog
import android.os.Bundle
import android.text.InputType
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.DatePicker
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class Page3Fragment : Fragment() {
    private lateinit var viewModel: MyViewModel
    private lateinit var noteAdapter: NoteAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        viewModel = ViewModelProvider(requireActivity())[MyViewModel::class.java]

        val view = inflater.inflate(R.layout.page3_fragment, container, false)
        val recyclerView = view.findViewById<RecyclerView>(R.id.recyclerView)
        val emptyMessage = view.findViewById<TextView>(R.id.emptyMessage)
        val searchInput = view.findViewById<EditText>(R.id.searchInput)
        val filterDatePicker = view.findViewById<DatePicker>(R.id.filterDatePicker)
        val filterDateButton = view.findViewById<Button>(R.id.filterDateButton)
        val clearFilterButton = view.findViewById<Button>(R.id.clearFilterButton)
        var selectedFilterDate: String? = null

        fun applyFilters() {
            val searchText = searchInput.text.toString()
            val currentNotes = viewModel.notes.value ?: emptyList()
            val filteredNotes = currentNotes.filter { note ->
                val matchesSearch = note.contains(searchText, ignoreCase = true)
                val matchesDate = selectedFilterDate == null || note.startsWith("$selectedFilterDate:")
                matchesSearch && matchesDate
            }.sortedByDescending { note ->
                viewModel.isNotePinned(note)
            }

            noteAdapter.updateNotes(filteredNotes)

            if (filteredNotes.isEmpty()) {
                emptyMessage.visibility = View.VISIBLE
                emptyMessage.text = if (currentNotes.isEmpty()) {
                    "You haven't saved any notes yet."
                } else {
                    "No matching notes found."
                }
            } else {
                emptyMessage.visibility = View.GONE
            }
        }


        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        noteAdapter = NoteAdapter(emptyList(), onEdit = { note ->
                showEditDialog(note)
            }, onDelete = { note ->
                showDeleteDialog(note)
            }, onPin = { note ->
                viewModel.togglePin(note)
                applyFilters()
            }, isPinned = { note ->
                viewModel.isNotePinned(note)
            }
        )

        recyclerView.adapter = noteAdapter

        viewModel.notes.observe(viewLifecycleOwner) { notes ->
            applyFilters()
        }

        searchInput.addTextChangedListener(object : android.text.TextWatcher {

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                applyFilters()
            }

            override fun afterTextChanged(s: android.text.Editable?) {}
        })

        filterDateButton.setOnClickListener {
            filterDatePicker.visibility = View.VISIBLE
        }

        filterDatePicker.init(filterDatePicker.year, filterDatePicker.month, filterDatePicker.dayOfMonth) { _, year, month, dayOfMonth ->
            selectedFilterDate = "$dayOfMonth/${month + 1}/$year"
            applyFilters()
        }

        clearFilterButton.setOnClickListener {
            selectedFilterDate = null
            filterDatePicker.visibility = View.GONE
            applyFilters()
        }

        return view
    }

    private fun showEditDialog(note: String) {
        val separatorIndex = note.indexOf(": ")
        val datePrefix = if (separatorIndex != -1) {
            note.substring(0, separatorIndex + 2)
        } else {
            ""
        }

        val noteContent = if (separatorIndex != -1) {
            note.substring(separatorIndex + 2)
        } else {
            note
        }

        val editText = EditText(requireContext()).apply {
            setText(noteContent)
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE
            setSelection(text.length)
        }

        AlertDialog.Builder(requireContext()).setTitle("Edit Note").setView(editText).setPositiveButton("Save") { _, _ ->
                val newContent = editText.text.toString().trim()
                if (newContent.isNotEmpty()) {
                    val updatedNote = datePrefix + newContent
                    viewModel.editNote(note, updatedNote)
                    Toast.makeText(requireContext(), "Note updated", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(requireContext(), "Note cannot be empty", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showDeleteDialog(note: String) {
        AlertDialog.Builder(requireContext()).setTitle("Delete Note").setMessage("Are you sure you want to delete this note?").setPositiveButton("Delete") { _, _ ->
                viewModel.deleteNote(note)
                Toast.makeText(requireContext(), "Note deleted", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}
