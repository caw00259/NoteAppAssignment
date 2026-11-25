package com.example.assignment_noteapp

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class MyViewModel(application: Application) : AndroidViewModel(application) {

    private val preferences = application.getSharedPreferences(
        "NoteTakingApp",
        Context.MODE_PRIVATE
    )

    private val _value = MutableLiveData<String>()

    val value: MutableLiveData<String>
        get() = _value

    val notes = MutableLiveData<MutableList<String>>()

    init {
        _value.value = "default"
        val savedNotes = preferences.getStringSet("saved_notes", emptySet()) ?: emptySet()
        notes.value = savedNotes.toMutableList()
    }

    fun addNote(note: String) {
        val updateNotes = notes.value?.toMutableList() ?: mutableListOf()
        updateNotes.add(note)
        notes.value = updateNotes
        preferences.edit().putStringSet("saved_notes", updateNotes.toSet()).apply()
    }
}
