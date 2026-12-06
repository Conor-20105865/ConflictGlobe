package com.example.conflictglobe

data class ExternalConflictEvent(
    val id: Long,
    val conflictId: Long,
    val conflictName: String,
    val country: String,
    val region: String,
    val sideA: String,
    val sideB: String,
    val latitude: Double,
    val longitude: Double,
    val startDate: String,
    val endDate: String,
    val violenceType: Int,
    val sourceArticle: String,
    val sourceHeadline: String,
    val codeStatus: String,
    val locationPrecision: Int,
    val activeYear: Boolean
)
