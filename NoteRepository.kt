package com.example.encryptedappp.data.repository

import com.example.encryptedappp.data.local.Note
import com.example.encryptedappp.data.local.NoteDao

class NoteRepository(private val dao: NoteDao) {

    suspend fun insert(note: Note) {
        dao.insert(note)
    }

    suspend fun getNotes(): List<Note> {
        return dao.getAllNotes()
    }

    suspend fun delete(note: Note) {
        dao.delete(note)
    }

    suspend fun update(note: Note) {
        dao.update(note)
    }
}