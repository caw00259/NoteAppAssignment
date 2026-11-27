package com.example.assignment_noteapp

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.DatePicker
import android.widget.EditText
import android.widget.TextView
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

        noteAdapter = NoteAdapter(emptyList())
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
}
