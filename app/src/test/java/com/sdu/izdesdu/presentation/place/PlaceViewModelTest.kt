package com.sdu.izdesdu.presentation.place

import com.sdu.izdesdu.domain.model.Note
import com.sdu.izdesdu.domain.model.Place
import com.sdu.izdesdu.domain.repository.NoteRepository
import com.sdu.izdesdu.domain.repository.PlaceRepository
import com.sdu.izdesdu.domain.usecase.AddNoteUseCase
import com.sdu.izdesdu.domain.usecase.DeleteNoteUseCase
import com.sdu.izdesdu.domain.usecase.GetPlaceByIdUseCase
import com.sdu.izdesdu.domain.usecase.GetPlaceNotesUseCase
import com.sdu.izdesdu.domain.usecase.UpdateNoteUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PlaceViewModelTest {

    private val library = Place(
        id = "library",
        title = "Библиотека",
        block = "Блок B",
        description = "Читальные залы",
        nearby = emptyList(),
        questionsCount = 3,
        colorHex = 0xFF2E7D32,
        mapX = 100f,
        mapY = 200f
    )

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun openPlace(placeId: String, notes: InMemoryNoteRepository) = PlaceViewModel(
        placeId = placeId,
        getPlaceByIdUseCase = GetPlaceByIdUseCase(FakePlaceRepository(listOf(library))),
        getPlaceNotesUseCase = GetPlaceNotesUseCase(notes),
        addNoteUseCase = AddNoteUseCase(notes),
        updateNoteUseCase = UpdateNoteUseCase(notes),
        deleteNoteUseCase = DeleteNoteUseCase(notes)
    )

    @Test
    fun init_loadsPlaceAndUnknownPlaceGivesNull() = runTest {
        val notes = InMemoryNoteRepository()

        assertEquals(library, openPlace("library", notes).uiState.value.place)
        assertNull(openPlace("unknown", notes).uiState.value.place)
    }

    @Test
    fun notesList_updatesWhenRepositoryChanges() = runTest {
        val notes = InMemoryNoteRepository()
        val viewModel = openPlace("library", notes)
        assertTrue(viewModel.uiState.value.notes.isEmpty())

        notes.addNote("library", "Выдача книг до 18:00")
        notes.addNote("canteen", "Чужая заметка")

        assertEquals(listOf("Выдача книг до 18:00"), viewModel.uiState.value.notes.map { it.text })
    }

    @Test
    fun addUpdateDelete_changeNotesInUiState() = runTest {
        val notes = InMemoryNoteRepository()
        val viewModel = openPlace("library", notes)

        viewModel.addNote("  Тихий зал на 2 этаже ")
        val added = viewModel.uiState.value.notes.single()
        assertEquals("Тихий зал на 2 этаже", added.text)

        viewModel.updateNote(added, "Тихий зал на 3 этаже")
        assertEquals("Тихий зал на 3 этаже", viewModel.uiState.value.notes.single().text)

        viewModel.deleteNote(viewModel.uiState.value.notes.single())
        assertTrue(viewModel.uiState.value.notes.isEmpty())
    }

    private class FakePlaceRepository(val allPlaces: List<Place>) : PlaceRepository {
        override fun getPlaces(): List<Place> = allPlaces

        override fun getPlace(id: String): Place? = allPlaces.find { it.id == id }
    }

    private class InMemoryNoteRepository : NoteRepository {
        val notes = MutableStateFlow<List<Note>>(emptyList())
        var nextId = 1L

        override fun observeNotes(placeId: String): Flow<List<Note>> =
            notes.map { list -> list.filter { it.placeId == placeId } }

        override suspend fun addNote(placeId: String, text: String) {
            notes.update { it + Note(id = nextId++, placeId = placeId, text = text, updatedAt = 0) }
        }

        override suspend fun updateNote(note: Note) {
            notes.update { list -> list.map { if (it.id == note.id) note else it } }
        }

        override suspend fun deleteNote(note: Note) {
            notes.update { list -> list.filterNot { it.id == note.id } }
        }
    }
}
