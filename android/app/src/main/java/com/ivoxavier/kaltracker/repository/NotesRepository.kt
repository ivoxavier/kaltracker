/*
 * 2022-2026  Ivo Xavier
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation; version 3.
 */

package com.ivoxavier.kaltracker.repository

import android.content.ContentValues
import android.util.Log
import com.ivoxavier.kaltracker.repository.models.NoteModel
import com.ivoxavier.kaltracker.repository.services.local.database.LocalStorage

class NotesRepository(
    private val localStorage: LocalStorage = LocalStorage.instance()
) {

    fun saveNote(note: String, date: String): Boolean {
        return saveNoteReturningId(note, date) != -1L
    }

    fun saveNoteReturningId(note: String, date: String): Long {
        return try {
            val db = localStorage.localstorage()
            val values = ContentValues().apply {
                put("id_user", 1)
                put("note", note)
                put("date", date)
            }
            db.insert("notes", null, values)
        } catch (e: Exception) {
            Log.w(TAG, "NotesRepository: Failed to save note", e)
            -1L
        }
    }

    fun deleteNote(id: Int): Boolean {
        return try {
            localStorage.localstorage().delete("notes", "id = ?", arrayOf(id.toString()))
            true
        } catch (e: Exception) {
            Log.w(TAG, "NotesRepository: Failed to delete note", e)
            false
        }
    }

    fun deleteNoteIfExists(id: Int): Boolean {
        return try {
            localStorage.localstorage().delete("notes", "id = ?", arrayOf(id.toString())) > 0
        } catch (e: Exception) {
            Log.w(TAG, "NotesRepository: Failed to delete note", e)
            false
        }
    }

    fun deleteAllNotes(): Boolean {
        return try {
            localStorage.localstorage().execSQL("DELETE FROM notes")
            true
        } catch (e: Exception) {
            Log.w(TAG, "NotesRepository: Failed to delete all notes", e)
            false
        }
    }

    fun getNotes(date: String = ""): List<NoteModel> {
        val notesList = mutableListOf<NoteModel>()
        try {
            val db = localStorage.localstorage()
            val cursor = if (date.isEmpty()) {
                db.rawQuery("SELECT id, note, date FROM notes WHERE id_user = 1 ORDER BY id DESC", null)
            } else {
                db.rawQuery("SELECT id, note, date FROM notes WHERE id_user = 1 AND date = ? ORDER BY id DESC", arrayOf(date))
            }
            cursor.use { c ->
                while (c.moveToNext()) {
                    notesList.add(
                        NoteModel(
                            id = c.getInt(c.getColumnIndexOrThrow("id")),
                            note = c.getString(c.getColumnIndexOrThrow("note")) ?: "",
                            date = c.getString(c.getColumnIndexOrThrow("date")) ?: ""
                        )
                    )
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "NotesRepository: Failed to get notes", e)
        }
        return notesList
    }

    companion object {
        private const val TAG = "NotesRepository"
    }
}
