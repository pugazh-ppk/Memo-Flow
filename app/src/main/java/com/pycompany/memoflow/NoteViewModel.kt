package com.memoflow.notes

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

class NoteViewModel(app: Application) : AndroidViewModel(app) {

    private val repository = NoteRepository(
        NoteDatabase.get(app).noteDao()
    )

    val notes = repository.notes

    fun save(title: String, body: String, existing: Note?) {
        viewModelScope.launch {
            if (existing == null) {
                repository.insert(
                    Note(title = title, body = body)
                )
            } else {
                repository.update(
                    existing.copy(
                        title = title,
                        body = body,
                        timestamp = System.currentTimeMillis()
                    )
                )
            }
        }
    }

    fun delete(note: Note) {
        viewModelScope.launch {
            repository.delete(note)
        }
    }
}