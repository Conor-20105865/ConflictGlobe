package com.example.conflictglobe

import android.content.Context
import java.util.Calendar

object ExternalConflictRepository {

    private const val CACHE_DURATION =
        24L * 60 * 60 * 1000

    @Synchronized
    fun load(
        context: Context,
        forceRefresh: Boolean = false
    ): List<ExternalConflict> {

        val cachedEvents = try {
            ExternalConflictCache.load(context)
        } catch (_: Exception) {
            emptyList()
        }

        val downloadedAt =
            ExternalConflictCache.downloadedAt(context)

        val cacheAge =
            System.currentTimeMillis() - downloadedAt

        if (!forceRefresh &&
            cachedEvents.isNotEmpty() &&
            cacheAge in 0 until CACHE_DURATION
        ) {
            return UcdpCsvParser.groupConflicts(cachedEvents)
        }

        val calendar = Calendar.getInstance()

        calendar.add(Calendar.MONTH, -1)

        var lastError: Exception? = null

        repeat(4) {

            val year = calendar.get(Calendar.YEAR)
            val month = calendar.get(Calendar.MONTH) + 1

            try {
                val events =
                    UcdpConflictSource.download(year, month)

                ExternalConflictCache.save(
                    context,
                    events,
                    year,
                    month
                )

                return UcdpCsvParser.groupConflicts(events)

            } catch (e: Exception) {
                lastError = e
            }

            calendar.add(Calendar.MONTH, -1)
        }

        if (cachedEvents.isNotEmpty()) {
            return UcdpCsvParser.groupConflicts(cachedEvents)
        }

        throw IllegalStateException(
            "Unable to retrieve external conflict data",
            lastError
        )
    }
}
