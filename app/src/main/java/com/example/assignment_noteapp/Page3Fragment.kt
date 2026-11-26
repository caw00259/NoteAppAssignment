package com.example.assignment_noteapp

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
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

        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        noteAdapter = NoteAdapter(emptyList())
        recyclerView.adapter = noteAdapter

        viewModel.notes.observe(viewLifecycleOwner) { notes ->
            val searchText = searchInput.text.toString()

            val filteredNotes = notes.filter { note ->
                note.contains(searchText, ignoreCase = true)
            }

            noteAdapter.updateNotes(filteredNotes)

            if (filteredNotes.isEmpty()) {
                emptyMessage.visibility = View.VISIBLE
                emptyMessage.text = if (searchText.isEmpty()){
                    "You haven't saved any notes yet"
                }else{
                    "No matching notes found"
                }
            } else {
                emptyMessage.visibility = View.GONE
            }
        }


        searchInput.addTextChangedListener(object : android.text.TextWatcher {

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val searchText = s.toString()
                val currentNotes = viewModel.notes.value ?: emptyList()
                val filteredNotes = currentNotes.filter { note ->
                    note.contains(searchText, ignoreCase = true)
                }

                noteAdapter.updateNotes(filteredNotes)

                if (filteredNotes.isEmpty()) {
                    emptyMessage.visibility = View.VISIBLE
                    emptyMessage.text = if (searchText.isEmpty()) {
                        "You haven't saved any notes yet."
                    } else {
                        "No matching notes found."
                    }
                } else {
                    emptyMessage.visibility = View.GONE
                }
            }

            override fun afterTextChanged(s: android.text.Editable?) {}
        })
        return view
    }
}
