package com.example.conflictglobe

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import android.util.AtomicFile
import java.io.File

object ExternalConflictCache {

    private const val FILE_NAME = "external_conflicts.json"

    fun save(
        context: Context,
        events: List<ExternalConflictEvent>,
        year: Int,
        month: Int
    ) {

        val array = JSONArray()

        events.forEach { event ->

            array.put(JSONObject().apply {
                put("id", event.id)
                put("conflictId", event.conflictId)
                put("conflictName", event.conflictName)
                put("country", event.country)
                put("region", event.region)
                put("sideA", event.sideA)
                put("sideB", event.sideB)
                put("latitude", event.latitude)
                put("longitude", event.longitude)
                put("startDate", event.startDate)
                put("endDate", event.endDate)
                put("violenceType", event.violenceType)
                put("sourceArticle", event.sourceArticle)
                put("sourceHeadline", event.sourceHeadline)
                put("codeStatus", event.codeStatus)
                put("locationPrecision", event.locationPrecision)
                put("activeYear", event.activeYear)
            })
        }

        val data = JSONObject().apply {
            put("year", year)
            put("month", month)
            put("downloadedAt", System.currentTimeMillis())
            put("events", array)
        }

        val file = AtomicFile(
            File(context.filesDir, FILE_NAME)
        )

        val stream = file.startWrite()

        try {
            stream.write(
                data.toString().toByteArray(Charsets.UTF_8)
            )

            file.finishWrite(stream)

        } catch (e: Exception) {
            file.failWrite(stream)
            throw e
        }
    }

    fun load(context: Context): List<ExternalConflictEvent> {

        val file = AtomicFile(
            File(context.filesDir, FILE_NAME)
        )

        if (!file.baseFile.exists()) {
            return emptyList()
        }

        val data = JSONObject(
            file.readFully().toString(Charsets.UTF_8)
        )

        val array = data.getJSONArray("events")
        val events = mutableListOf<ExternalConflictEvent>()

        for (i in 0 until array.length()) {

            val event = array.getJSONObject(i)

            events.add(
                ExternalConflictEvent(
                    id = event.getLong("id"),
                    conflictId = event.getLong("conflictId"),
                    conflictName = event.getString("conflictName"),
                    country = event.getString("country"),
                    region = event.getString("region"),
                    sideA = event.getString("sideA"),
                    sideB = event.getString("sideB"),
                    latitude = event.getDouble("latitude"),
                    longitude = event.getDouble("longitude"),
                    startDate = event.getString("startDate"),
                    endDate = event.getString("endDate"),
                    violenceType = event.getInt("violenceType"),
                    sourceArticle = event.getString("sourceArticle"),
                    sourceHeadline = event.getString("sourceHeadline"),
                    codeStatus = event.getString("codeStatus"),
                    locationPrecision = event.getInt("locationPrecision"),
                    activeYear = event.getBoolean("activeYear")
                )
            )
        }

        return events
    }

    fun downloadedAt(context: Context): Long {

        val file = AtomicFile(
            File(context.filesDir, FILE_NAME)
        )

        return try {
            val data = JSONObject(
                file.readFully().toString(Charsets.UTF_8)
            )

            data.getLong("downloadedAt")

        } catch (_: Exception) {
            0L
        }
    }
}
