package com.sdu.izdesdu.data.local

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PlaceLocalDataSourceTest {
    private val places = PlaceLocalDataSource().loadPlaces()

    @Test
    fun mapContainsSevenDistinctDestinationsWithPositiveCoordinates() {
        val ids = places.map { it.id }
        assertEquals(7, ids.size)
        assertEquals(setOf("block_i", "medical", "canteen", "halls", "library", "dorm", "gym"), ids.toSet())
        for (place in places) {
            assertTrue(place.id, place.mapX.isFinite() && place.mapX > 0f)
            assertTrue(place.id, place.mapY.isFinite() && place.mapY > 0f)
        }
    }

    @Test
    fun advertisedQuestionCountMatchesTheRouteForEachDestination() {
        val routes = RouteLocalDataSource { id -> id.toString() }.loadRoutes()
        for (place in places) {
            val route = routes.single { it.toPlaceId == place.id }
            assertEquals(place.id, route.checkpoints.size, place.questionsCount)
        }
    }
}
