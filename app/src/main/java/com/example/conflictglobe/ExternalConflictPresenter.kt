package com.example.conflictglobe

import android.content.Context
import android.os.Handler
import android.os.Looper
import java.util.concurrent.Executors

class ExternalConflictPresenter(
    private var view: ExternalConflictView?
) {

    private val executor = Executors.newSingleThreadExecutor()

    private val mainHandler = Handler(Looper.getMainLooper())

    private var conflicts = emptyList<ExternalConflict>()

    private var currentQuery = ""

    private var isLoading = false

    fun load(
        context: Context,
        forceRefresh: Boolean = false
    ) {

        if (isLoading || view == null) return

        isLoading = true

        view?.showExternalLoading(true)

        val appContext = context.applicationContext

        executor.execute {

            try {

                val result = ExternalConflictRepository.load(
                    appContext,
                    forceRefresh
                )

                mainHandler.post {

                    isLoading = false

                    conflicts = result

                    view?.showExternalLoading(false)

                    search(currentQuery)
                }

            } catch (e: Exception) {

                mainHandler.post {

                    isLoading = false

                    view?.showExternalLoading(false)

                    view?.showExternalError(
                        e.message ?: "Failed to load external conflicts"
                    )
                }
            }
        }
    }

    fun search(query: String) {

        currentQuery = query.trim()

        val filtered = conflicts.filter { conflict ->

            currentQuery.isBlank() ||

            conflict.name.contains(
                currentQuery,
                ignoreCase = true
            ) ||

            conflict.country.contains(
                currentQuery,
                ignoreCase = true
            ) ||

            conflict.region.contains(
                currentQuery,
                ignoreCase = true
            ) ||

            conflict.parties.any {
                it.contains(
                    currentQuery,
                    ignoreCase = true
                )
            }
        }

        view?.showExternalConflicts(filtered)
    }

    fun destroy() {

        view = null

        executor.shutdownNow()

        mainHandler.removeCallbacksAndMessages(null)
    }
}
