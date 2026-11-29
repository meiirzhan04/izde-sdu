package com.sdu.izdesdu.data.work

import androidx.work.WorkInfo
import com.sdu.izdesdu.domain.model.WeatherSyncWorkState
import java.util.UUID
import org.junit.Assert.assertEquals
import org.junit.Test

class WorkInfoStateMapperTest {

    @Test
    fun workInfoState_mapsAllStatesToWeatherSyncWorkState() {
        assertEquals(WeatherSyncWorkState.ENQUEUED, WorkInfo.State.ENQUEUED.toWeatherSyncWorkState())
        assertEquals(WeatherSyncWorkState.ENQUEUED, WorkInfo.State.BLOCKED.toWeatherSyncWorkState())
        assertEquals(WeatherSyncWorkState.RUNNING, WorkInfo.State.RUNNING.toWeatherSyncWorkState())
        assertEquals(WeatherSyncWorkState.SUCCEEDED, WorkInfo.State.SUCCEEDED.toWeatherSyncWorkState())
        assertEquals(WeatherSyncWorkState.FAILED, WorkInfo.State.FAILED.toWeatherSyncWorkState())
        assertEquals(WeatherSyncWorkState.CANCELLED, WorkInfo.State.CANCELLED.toWeatherSyncWorkState())
    }

    @Test
    fun workInfoList_whenEmpty_mapsToIdle() {
        assertEquals(WeatherSyncWorkState.IDLE, emptyList<WorkInfo>().toWeatherSyncWorkState())
    }

    @Test
    fun workInfoList_mapsSingleWorkInfoState() {
        assertEquals(
            WeatherSyncWorkState.SUCCEEDED,
            listOf(workInfo(WorkInfo.State.SUCCEEDED)).toWeatherSyncWorkState()
        )
        assertEquals(
            WeatherSyncWorkState.FAILED,
            listOf(workInfo(WorkInfo.State.FAILED)).toWeatherSyncWorkState()
        )
        assertEquals(
            WeatherSyncWorkState.CANCELLED,
            listOf(workInfo(WorkInfo.State.CANCELLED)).toWeatherSyncWorkState()
        )
    }

    @Test
    fun workInfoList_prioritizesActiveStatesOverTerminalStates() {
        val withRunning = listOf(
            workInfo(WorkInfo.State.CANCELLED),
            workInfo(WorkInfo.State.ENQUEUED),
            workInfo(WorkInfo.State.RUNNING)
        )
        assertEquals(WeatherSyncWorkState.RUNNING, withRunning.toWeatherSyncWorkState())

        val withEnqueued = listOf(
            workInfo(WorkInfo.State.FAILED),
            workInfo(WorkInfo.State.BLOCKED)
        )
        assertEquals(WeatherSyncWorkState.ENQUEUED, withEnqueued.toWeatherSyncWorkState())
    }

    private fun workInfo(state: WorkInfo.State): WorkInfo = WorkInfo(
        id = UUID.randomUUID(),
        state = state,
        tags = emptySet()
    )
}
