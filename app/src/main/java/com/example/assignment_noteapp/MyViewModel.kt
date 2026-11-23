package com.example.assignment_noteapp

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class MyViewModel : ViewModel() {

    private val _value = MutableLiveData<String>()

    val value: MutableLiveData<String>
        get() = _value

    val notes = MutableLiveData<MutableList<String>>()

    init {
        _value.value = "default"
        notes.value = mutableListOf()
    }

    fun addNote(note: String) {
        val currentNotes = notes.value ?: mutableListOf()
        currentNotes.add(note)
        notes.value = currentNotes
    }
}
