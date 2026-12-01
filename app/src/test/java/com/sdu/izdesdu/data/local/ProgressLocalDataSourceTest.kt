package com.sdu.izdesdu.data.local

import com.sdu.izdesdu.domain.model.AnswerResult
import org.junit.Assert.assertEquals
import org.junit.Test

class ProgressLocalDataSourceTest {
    private val source = ProgressLocalDataSource()
    private val wrong = AnswerResult(false, 0)
    private val correct = AnswerResult(true, 10)

    @Test
    fun retriesCountAsMistakesAndASolvedCheckpointCanOnlyAwardPointsOnce() {
        source.recordRouteAnswer("library", 1, 0, wrong)
        source.recordRouteAnswer("library", 1, 1, wrong)
        source.recordRouteAnswer("library", 1, 2, correct)
        val solved = source.progress.value
        val route = solved.routeProgress.getValue("library")
        assertEquals(2, route.mistakes)
        assertEquals(10, route.earnedPoints)
        assertEquals(10, solved.totalScore)
        assertEquals(3, solved.answeredCount)
        assertEquals(1, solved.correctCount)
        source.recordRouteAnswer("library", 1, 2, correct)
        source.recordRouteAnswer("library", 1, 1, wrong)
        assertEquals(solved, source.progress.value)
    }

    @Test
    fun routeStepsStartAtOneAndOnlyMoveForwardForTheirOwnRoute() {
        source.setRouteStep("library", -1)
        assertEquals(1, source.progress.value.routeSteps["library"])
        source.setRouteStep("library", 3)
        source.setRouteStep("library", 2)
        source.setRouteStep("dorm", 2)
        assertEquals(mapOf("library" to 3, "dorm" to 2), source.progress.value.routeSteps)
    }

    @Test
    fun completingARouteFreezesItsAnswersAndOtherRoutesCanStillEarnPoints() {
        source.recordRouteAnswer("library", 1, 2, correct)
        source.markRouteCompleted("library")
        val completed = source.progress.value
        assertEquals(setOf("library"), completed.completedRouteIds)
        source.markRouteCompleted("library")
        source.recordRouteAnswer("library", 2, 2, correct)
        assertEquals(completed, source.progress.value)
        source.recordRouteAnswer("dorm", 1, 2, correct)
        assertEquals(20, source.progress.value.totalScore)
        assertEquals(10, source.progress.value.routeProgress.getValue("dorm").earnedPoints)
    }
}
