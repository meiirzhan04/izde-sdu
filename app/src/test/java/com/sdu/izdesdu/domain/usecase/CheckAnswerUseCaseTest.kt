package com.sdu.izdesdu.domain.usecase

import com.sdu.izdesdu.domain.model.AnswerResult
import com.sdu.izdesdu.domain.model.Question
import org.junit.Assert.assertEquals
import org.junit.Test

class CheckAnswerUseCaseTest {
    private val check = CheckAnswerUseCase()
    private val question = Question("Which block?", listOf("A", "B", "F", "I"), 2, "")

    @Test
    fun onlyTheConfiguredOptionEarnsTenPoints() {
        for (correctIndex in question.options.indices) {
            val item = question.copy(correctIndex = correctIndex)
            for (selected in item.options.indices) {
                val expected = if (selected == correctIndex) AnswerResult(true, 10) else AnswerResult(false, 0)
                assertEquals("key=$correctIndex, selection=$selected", expected, check(item, selected))
            }
        }
    }

    @Test
    fun outOfRangeIndicesNeverEarnPointsEvenWhenTheyMatchTheKey() {
        for (index in listOf(-1, question.options.size)) {
            assertEquals(AnswerResult(false, 0), check(question.copy(correctIndex = index), index))
        }
    }
}
