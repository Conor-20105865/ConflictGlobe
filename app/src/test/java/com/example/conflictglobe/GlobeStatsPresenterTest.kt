package com.example.conflictglobe

import org.junit.Assert.assertEquals
import org.junit.Test

class GlobeStatsPresenterTest {

    private class TestView : GlobeStatsView {

        var total = 0
        var active = 0
        var ceasefire = 0
        var ended = 0

        override fun showStats(
            total: Int,
            active: Int,
            ceasefire: Int,
            ended: Int
        ) {
            this.total = total
            this.active = active
            this.ceasefire = ceasefire
            this.ended = ended
        }
    }

    @Test
    fun emptyConflictListReturnsZero() {
        val view = TestView()
        val presenter = GlobeStatsPresenter(view)

        presenter.refreshStats(emptyList())

        assertEquals(0, view.total)
        assertEquals(0, view.active)
        assertEquals(0, view.ceasefire)
        assertEquals(0, view.ended)
    }

    @Test
    fun activeConflictIsCountedCorrectly() {
        val view = TestView()
        val presenter = GlobeStatsPresenter(view)

        val conflict = Conflict(
            name = "Test Conflict",
            region = "Test Region",
            startDate = "",
            status = "Active",
            severity = "High",
            latitude = 10.0,
            longitude = 20.0,
            description = ""
        )

        presenter.refreshStats(listOf(conflict))

        assertEquals(1, view.total)
        assertEquals(1, view.active)
        assertEquals(0, view.ceasefire)
        assertEquals(0, view.ended)
    }
}
