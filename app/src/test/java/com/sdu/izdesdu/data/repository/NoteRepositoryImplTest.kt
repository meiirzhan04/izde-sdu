package com.sdu.izdesdu.data.repository

import com.sdu.izdesdu.data.local.db.NoteDao
import com.sdu.izdesdu.data.local.db.NoteEntity
import com.sdu.izdesdu.domain.model.Note
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NoteRepositoryImplTest {

    @Test
    fun addNote_savesEntityWithCurrentTimeAndObserveNotesReturnsOnlyThisPlace() = runTest {
        val dao = FakeNoteDao()
        val repository = NoteRepositoryImpl(dao, currentTime = { 500L })

        repository.addNote("library", "Выдача книг до 18:00")
        repository.addNote("canteen", "Кофе дешевле до 10:00")

        val expected = listOf(Note(id = 1, placeId = "library", text = "Выдача книг до 18:00", updatedAt = 500))
        assertEquals(expected, repository.observeNotes("library").first())
    }

    @Test
    fun observeNotes_returnsNewestNoteFirst() = runTest {
        val dao = FakeNoteDao()
        var now = 100L
        val repository = NoteRepositoryImpl(dao, currentTime = { now })

        repository.addNote("library", "Старая заметка")
        now = 200L
        repository.addNote("library", "Новая заметка")

        val texts = repository.observeNotes("library").first().map { it.text }
        assertEquals(listOf("Новая заметка", "Старая заметка"), texts)
    }

    @Test
    fun updateNote_changesTextAndRefreshesUpdatedAt() = runTest {
        val dao = FakeNoteDao()
        var now = 100L
        val repository = NoteRepositoryImpl(dao, currentTime = { now })
        repository.addNote("library", "Тихий зал на 2 этаже")
        val saved = repository.observeNotes("library").first().single()

        now = 900L
        repository.updateNote(saved.copy(text = "Тихий зал на 3 этаже"))

        val updated = repository.observeNotes("library").first().single()
        assertEquals("Тихий зал на 3 этаже", updated.text)
        assertEquals(900L, updated.updatedAt)
        assertEquals(saved.id, updated.id)
    }

    @Test
    fun deleteNote_removesNote() = runTest {
        val dao = FakeNoteDao()
        val repository = NoteRepositoryImpl(dao, currentTime = { 100L })
        repository.addNote("library", "Удалить меня")
        val saved = repository.observeNotes("library").first().single()

        repository.deleteNote(saved)

        assertTrue(repository.observeNotes("library").first().isEmpty())
    }

    private class FakeNoteDao : NoteDao {
        val notes = MutableStateFlow<List<NoteEntity>>(emptyList())
        var nextId = 1L

        override fun observeNotesForPlace(placeId: String): Flow<List<NoteEntity>> =
            notes.map { list -> list.filter { it.placeId == placeId }.sortedByDescending { it.updatedAt } }

        override suspend fun insert(note: NoteEntity): Long {
            val id = nextId++
            notes.update { it + note.copy(id = id) }
            return id
        }

        override suspend fun update(note: NoteEntity) {
            notes.update { list -> list.map { if (it.id == note.id) note else it } }
        }

        override suspend fun delete(note: NoteEntity) {
            notes.update { list -> list.filterNot { it.id == note.id } }
        }
    }
}
