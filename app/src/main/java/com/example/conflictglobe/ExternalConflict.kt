package com.example.conflictglobe

data class ExternalConflict(
    val id: Long,
    val name: String,
    val country: String,
    val region: String,
    val events: List<ExternalConflictEvent>
) {

    val eventCount: Int
        get() = events.size

    val earliestEventDate: String
        get() = events.minOfOrNull {
            it.startDate
        } ?: ""

    val latestEventDate: String
        get() = events.maxOfOrNull {
            it.endDate
        } ?: ""

    val latestEvent: ExternalConflictEvent?
        get() = events.maxByOrNull {
            it.endDate
        }

    val pendingReviewCount: Int
        get() = events.count {
            it.codeStatus != "Clear"
        }

    val parties: List<String>
        get() = events.flatMap {
            listOf(it.sideA, it.sideB)
        }.filter {
            it.isNotBlank()
        }.distinct()
}
