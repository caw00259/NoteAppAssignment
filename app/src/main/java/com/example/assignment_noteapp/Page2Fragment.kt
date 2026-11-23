package com.example.assignment_noteapp

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import kotlin.collections.get

class Page2Fragment : Fragment() {

    lateinit var viewModel: MyViewModel

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

        viewModel = activity?.run {
            ViewModelProvider(this)[MyViewModel::class.java]
        } ?: throw Exception("Invalid Activity")

        val v = inflater.inflate(R.layout.page2_fragment, container, false)
        val valueView = v.findViewById<TextView>(R.id.textView)
        val noteInput = v.findViewById<EditText>(R.id.noteInput)
        val saveButton = v.findViewById<Button>(R.id.saveButton)
        val valueObserver = Observer<String> { newValue ->
            valueView.text = newValue
        }

        viewModel.value.observe(viewLifecycleOwner, valueObserver)

        saveButton.setOnClickListener {
            val noteText = noteInput.text.toString().trim()
            val selectedDate = viewModel.value.value

            if (noteText.isNotEmpty()) {
                val completeNote = "$selectedDate: $noteText"
                viewModel.addNote(completeNote)
                noteInput.text.clear()

                Toast.makeText(requireContext(), "Note saved", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(requireContext(), "Please enter a note", Toast.LENGTH_SHORT).show()
            }
        }
        return v
    }
}
