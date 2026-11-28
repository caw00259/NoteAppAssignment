package com.example.assignment_noteapp

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData

class MyViewModel(application: Application) : AndroidViewModel(application) {

    private val preferences = application.getSharedPreferences(
        "NoteTakingApp",
        Context.MODE_PRIVATE
    )

    private val _value = MutableLiveData<String>()

    val value: MutableLiveData<String>
        get() = _value

    val notes = MutableLiveData<MutableList<String>>()
    private val pinnedNotes = mutableSetOf<String>()

    init {
        _value.value = "default"
        val savedNotes = preferences.getStringSet("saved_notes", emptySet()) ?: emptySet()
        notes.value = savedNotes.toMutableList()

        val savedPinnedNotes = preferences.getStringSet("pinned_notes", emptySet()) ?: emptySet()
        pinnedNotes.addAll(savedPinnedNotes)
    }

    fun addNote(note: String) {
        val updateNotes = notes.value?.toMutableList() ?: mutableListOf()
        updateNotes.add(note)
        notes.value = updateNotes
        saveNotes(updateNotes)
    }

    fun editNote(oldNote: String, newNote: String) {
        val updatedNotes = notes.value?.toMutableList() ?: mutableListOf()
        val index = updatedNotes.indexOf(oldNote)
        if (index != -1) {
            updatedNotes[index] = newNote

            if (pinnedNotes.remove(oldNote)) {
                pinnedNotes.add(newNote)
                preferences.edit().putStringSet("pinned_notes", pinnedNotes.toSet()).apply()
            }

            notes.value = updatedNotes
            saveNotes(updatedNotes)
        }
    }

    fun deleteNote(note: String) {
        val updatedNotes = notes.value?.toMutableList() ?: mutableListOf()
        updatedNotes.remove(note)

        pinnedNotes.remove(note)
        preferences.edit().putStringSet("pinned_notes", pinnedNotes.toSet()).apply()

        notes.value = updatedNotes
        saveNotes(updatedNotes)
    }

    fun togglePin(note: String) {
        if (pinnedNotes.contains(note)) {
            pinnedNotes.remove(note)
        } else {
            pinnedNotes.add(note)
        }

        preferences.edit()
            .putStringSet("pinned_notes", pinnedNotes.toSet())
            .apply()
    }

    fun isNotePinned(note: String): Boolean {
        return pinnedNotes.contains(note)
    }

    private fun saveNotes(updatedNotes: List<String>) {
        preferences.edit()
            .putStringSet("saved_notes", updatedNotes.toSet())
            .apply()
    }
}
