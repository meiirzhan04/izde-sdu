package com.sdu.izdesdu.data.mapper

import com.sdu.izdesdu.data.local.db.NoteEntity
import com.sdu.izdesdu.domain.model.Note
import org.junit.Assert.assertEquals
import org.junit.Test

class NoteMapperTest {
    private val entity = NoteEntity(id = 42, placeId = "library", text = "Тихий зал", updatedAt = 1700000000123L)
    private val note = Note(id = 42, placeId = "library", text = "Тихий зал", updatedAt = 1700000000123L)

    @Test
    fun storedNotePreservesEveryFieldInTheDomainModel() {
        assertEquals(note, entity.toDomain())
    }

    @Test
    fun editedNotePreservesEveryFieldForStorage() {
        assertEquals(entity, note.toEntity())
    }
}
