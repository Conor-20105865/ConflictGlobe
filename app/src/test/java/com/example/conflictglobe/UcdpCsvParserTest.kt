package com.example.conflictglobe

import org.junit.Assert.*
import org.junit.Test
import java.io.StringReader

class UcdpCsvParserTest {

    private val header =
        "id,conflict_new_id,conflict_name,country,region," +
        "side_a,side_b,latitude,longitude,date_start,date_end," +
        "type_of_violence,source_article,source_headline," +
        "code_status,where_prec,active_year"

    private fun row(
        id: Long = 1,
        conflictId: Long = 100,
        country: String = "Ireland",
        latitude: Double = 52.0,
        longitude: Double = -7.0
    ): String {
        return "$id,$conflictId,Test Conflict,$country,Europe," +
                "Side A,Side B,$latitude,$longitude," +
                "2026-10-01,2026-10-02,1,Test Source," +
                "\"Example headline, with comma\",Clear,1,true"
    }

    private fun parse(
        vararg rows: String
    ): List<ExternalConflictEvent> {
        val csv = (listOf(header) + rows).joinToString("\n")

        return UcdpCsvParser.parse(StringReader(csv))
    }

    @Test
    fun parsesValidEvent() {
        val events = parse(row())

        assertEquals(1, events.size)
        assertEquals(100L, events.first().conflictId)
        assertEquals("Test Conflict", events.first().conflictName)
        assertEquals("Ireland", events.first().country)
        assertTrue(events.first().activeYear)
    }

    @Test
    fun handlesQuotedCommas() {
        val events = parse(row())

        assertEquals(
            "Example headline, with comma",
            events.first().sourceHeadline
        )
    }

    @Test
    fun removesDuplicateEvents() {
        val events = parse(row(), row())

        assertEquals(1, events.size)
    }

    @Test
    fun rejectsInvalidLatitude() {
        val events = parse(row(latitude = 100.0))

        assertTrue(events.isEmpty())
    }

    @Test
    fun rejectsInvalidLongitude() {
        val events = parse(row(longitude = 200.0))

        assertTrue(events.isEmpty())
    }

    @Test
    fun groupsRelatedEvents() {
        val events = parse(
            row(id = 1),
            row(id = 2)
        )

        val conflicts = UcdpCsvParser.groupConflicts(events)

        assertEquals(1, conflicts.size)
        assertEquals(2, conflicts.first().eventCount)
    }

    @Test
    fun separatesDifferentCountries() {
        val events = parse(
            row(id = 1, country = "Ireland"),
            row(id = 2, country = "France")
        )

        val conflicts = UcdpCsvParser.groupConflicts(events)

        assertEquals(2, conflicts.size)
    }

    @Test
    fun separatesDifferentConflicts() {
        val events = parse(
            row(id = 1, conflictId = 100),
            row(id = 2, conflictId = 200)
        )

        val conflicts = UcdpCsvParser.groupConflicts(events)

        assertEquals(2, conflicts.size)
    }

    @Test
    fun parsesRealUcdpDataset() {

        val stream = requireNotNull(
            javaClass.classLoader?.getResourceAsStream(
                "GEDEvent_v26_0_10.csv"
            )
        )

        val events = stream.bufferedReader().use {
            UcdpCsvParser.parse(it)
        }

        val conflicts = UcdpCsvParser.groupConflicts(events)

        println("Parsed events: ${events.size}")
        println("Grouped conflicts: ${conflicts.size}")

        assertEquals(2418, events.size)
        assertEquals(190, conflicts.size)

        assertEquals(
            events.size,
            conflicts.sumOf { it.eventCount }
        )
    }
}
