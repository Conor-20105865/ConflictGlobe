package com.example.conflictglobe

class GlobeStatsPresenter(
    private val view: GlobeStatsView
) {

    fun refreshStats(conflicts: List<Conflict>) {
        val total = conflicts.size

        val active = conflicts.count {
            it.status.equals("Active", ignoreCase = true)
        }

        val ceasefire = conflicts.count {
            it.status.equals("Ceasefire", ignoreCase = true)
        }

        val ended = conflicts.count {
            it.status.equals("Ended", ignoreCase = true)
        }

        view.showStats(total, active, ceasefire, ended)
    }
}
