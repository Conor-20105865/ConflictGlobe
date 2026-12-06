package com.example.conflictglobe

interface GlobeStatsView {
    fun showStats(
        total: Int,
        active: Int,
        ceasefire: Int,
        ended: Int
    )
}
