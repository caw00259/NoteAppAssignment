package com.example.assignment_noteapp

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class MyViewModel : ViewModel() {

    private val _value = MutableLiveData<String>()

    val value: MutableLiveData<String>
        get() = _value

    init {
        _value.value = "default"
    }

}
