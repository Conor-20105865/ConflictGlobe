package com.example.conflictglobe

import org.junit.Assert.assertEquals
import org.junit.Test

class ConflictListPresenterTest {

    private class TestView : ConflictListView {

        var results = emptyList<Conflict>()

        override fun showConflicts(conflicts: List<Conflict>) {
            results = conflicts
        }
    }

    private val conflicts = listOf(
        Conflict(
            name = "Conflict A",
            region = "Europe",
            startDate = "",
            status = "Active",
            severity = "High",
            latitude = 50.0,
            longitude = 30.0,
            description = ""
        ),
        Conflict(
            name = "Conflict B",
            region = "Africa",
            startDate = "",
            status = "Ended",
            severity = "Low",
            latitude = 15.0,
            longitude = 30.0,
            description = ""
        )
    )

    @Test
    fun searchByRegion() {
        val view = TestView()
        val presenter = ConflictListPresenter(view)

        presenter.filterConflicts(
            conflicts, "Europe", "All", "All"
        )

        assertEquals(1, view.results.size)
        assertEquals("Conflict A", view.results.first().name)
    }

    @Test
    fun filterByStatus() {
        val view = TestView()
        val presenter = ConflictListPresenter(view)

        presenter.filterConflicts(
            conflicts, "", "Ended", "All"
        )

        assertEquals(1, view.results.size)
        assertEquals("Conflict B", view.results.first().name)
    }

    @Test
    fun emptySearchReturnsAllConflicts() {
        val view = TestView()
        val presenter = ConflictListPresenter(view)

        presenter.filterConflicts(
            conflicts, "", "All", "All"
        )

        assertEquals(2, view.results.size)
    }
}
