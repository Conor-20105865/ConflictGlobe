package com.example.conflictglobe

import com.opencsv.CSVReader
import java.io.Reader

object UcdpCsvParser {

    fun parse(reader: Reader): List<ExternalConflictEvent> {

        val events = mutableListOf<ExternalConflictEvent>()

        CSVReader(reader).use { csv ->

            val headers = csv.readNext()
                ?: return emptyList()

            val columns = headers.mapIndexed { index, name ->
                name.trim().removePrefix("\uFEFF") to index
            }.toMap()

            fun value(row: Array<String>, name: String): String {
                val index = columns[name]
                    ?: error("Missing CSV column: $name")

                return row.getOrNull(index)?.trim() ?: ""
            }

            while (true) {

                val row = csv.readNext() ?: break

                val id = value(row, "id").toLongOrNull()
                    ?: continue

                val conflictId = value(row, "conflict_new_id")
                    .toLongOrNull() ?: continue

                val latitude = value(row, "latitude")
                    .toDoubleOrNull() ?: continue

                val longitude = value(row, "longitude")
                    .toDoubleOrNull() ?: continue

                if (latitude !in -90.0..90.0 ||
                    longitude !in -180.0..180.0
                ) {
                    continue
                }

                events.add(
                    ExternalConflictEvent(
                        id = id,
                        conflictId = conflictId,
                        conflictName = value(row, "conflict_name"),
                        country = value(row, "country"),
                        region = value(row, "region"),
                        sideA = value(row, "side_a"),
                        sideB = value(row, "side_b"),
                        latitude = latitude,
                        longitude = longitude,
                        startDate = value(row, "date_start").take(10),
                        endDate = value(row, "date_end").take(10),
                        violenceType = value(row, "type_of_violence")
                            .toIntOrNull() ?: 0,
                        sourceArticle = value(row, "source_article"),
                        sourceHeadline = value(row, "source_headline"),
                        codeStatus = value(row, "code_status"),
                        locationPrecision = value(row, "where_prec")
                            .toIntOrNull() ?: 0,
                        activeYear = value(row, "active_year")
                            .equals("true", ignoreCase = true)
                    )
                )
            }
        }

        return events.distinctBy { it.id }
    }

    fun groupConflicts(
        events: List<ExternalConflictEvent>
    ): List<ExternalConflict> {

        return events.groupBy {
            Pair(it.conflictId, it.country)
        }.map { (_, groupedEvents) ->

            val first = groupedEvents.first()

            ExternalConflict(
                id = first.conflictId,
                name = first.conflictName,
                country = first.country,
                region = first.region,
                events = groupedEvents.sortedByDescending {
                    it.endDate
                }
            )

        }.sortedByDescending {
            it.latestEventDate
        }
    }
}
