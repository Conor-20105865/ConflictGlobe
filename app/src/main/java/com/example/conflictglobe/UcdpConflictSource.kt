package com.example.conflictglobe

import java.net.HttpURLConnection
import java.net.URL

object UcdpConflictSource {

    private const val BASE_URL =
        "https://ucdp.uu.se/downloads/candidateged/"

    fun download(
        year: Int,
        month: Int
    ): List<ExternalConflictEvent> {

        require(month in 1..12)

        val shortYear = year % 100

        val filename =
            "GEDEvent_v${shortYear}_0_${month}.csv"

        val url = URL(BASE_URL + filename)

        val connection =
            url.openConnection() as HttpURLConnection

        try {
            connection.requestMethod = "GET"
            connection.connectTimeout = 15000
            connection.readTimeout = 30000

            val responseCode = connection.responseCode

            if (responseCode != HttpURLConnection.HTTP_OK) {
                error("UCDP download failed: HTTP $responseCode")
            }

            val events = connection.inputStream
                .bufferedReader(Charsets.UTF_8)
                .use {
                    UcdpCsvParser.parse(it)
                }

            require(events.isNotEmpty()) {
                "Downloaded dataset contains no valid events"
            }

            return events

        } finally {
            connection.disconnect()
        }
    }
}
