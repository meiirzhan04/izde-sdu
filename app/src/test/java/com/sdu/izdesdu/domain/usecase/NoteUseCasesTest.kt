package com.sdu.izdesdu.domain.usecase

import com.sdu.izdesdu.domain.model.Note
import com.sdu.izdesdu.domain.repository.NoteRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NoteUseCasesTest {

    private val note = Note(id = 7, placeId = "library", text = "Тихий зал на 2 этаже", updatedAt = 100)

    @Test
    fun addNote_trimsTextBeforeSaving() = runTest {
        val repository = RecordingNoteRepository()

        AddNoteUseCase(repository)("library", "   Выдача книг до 18:00  ")

        assertEquals(listOf("library" to "Выдача книг до 18:00"), repository.added)
    }

    @Test
    fun addNote_ignoresEmptyAndBlankText() = runTest {
        val repository = RecordingNoteRepository()
        val addNote = AddNoteUseCase(repository)

        addNote("library", "")
        addNote("library", "   \n ")

        assertTrue(repository.added.isEmpty())
    }

    @Test
    fun updateNote_savesTrimmedNewText() = runTest {
        val repository = RecordingNoteRepository()

        UpdateNoteUseCase(repository)(note, "  Тихий зал на 3 этаже ")

        assertEquals(listOf(note.copy(text = "Тихий зал на 3 этаже")), repository.updated)
    }

    @Test
    fun updateNote_ignoresUnchangedText() = runTest {
        val repository = RecordingNoteRepository()

        UpdateNoteUseCase(repository)(note, "  ${note.text}  ")

        assertTrue(repository.updated.isEmpty())
    }

    @Test
    fun updateNote_ignoresBlankText() = runTest {
        val repository = RecordingNoteRepository()

        UpdateNoteUseCase(repository)(note, "    ")

        assertTrue(repository.updated.isEmpty())
    }

    @Test
    fun deleteNote_passesNoteToRepository() = runTest {
        val repository = RecordingNoteRepository()

        DeleteNoteUseCase(repository)(note)

        assertEquals(listOf(note), repository.deleted)
    }

    private class RecordingNoteRepository : NoteRepository {
        val added = mutableListOf<Pair<String, String>>()
        val updated = mutableListOf<Note>()
        val deleted = mutableListOf<Note>()

        override fun observeNotes(placeId: String): Flow<List<Note>> = flowOf(emptyList())

        override suspend fun addNote(placeId: String, text: String) {
            added += placeId to text
        }

        override suspend fun updateNote(note: Note) {
            updated += note
        }

        override suspend fun deleteNote(note: Note) {
            deleted += note
        }
    }
}
