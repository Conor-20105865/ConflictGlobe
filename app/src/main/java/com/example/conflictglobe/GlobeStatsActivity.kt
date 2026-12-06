package com.example.conflictglobe

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import org.maplibre.android.MapLibre
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.annotations.MarkerOptions
import org.maplibre.android.geometry.LatLng
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Color
import org.maplibre.android.annotations.IconFactory
import android.content.Intent
import org.maplibre.android.annotations.Marker

class GlobeStatsActivity : AppCompatActivity() {

    private var conflictMap: MapLibreMap? = null
    private var mapReady = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        MapLibre.getInstance(this)

        setContentView(R.layout.activity_globe_stats)

        mapView = findViewById(R.id.mapView)
        mapView.onCreate(savedInstanceState)

        ConflictStore.load(this)

        mapView.getMapAsync { map ->
            conflictMap = map

            map.setStyle(
                Style.Builder()
                    .fromUri("https://tiles.openfreemap.org/styles/liberty")
            ) {
                mapReady = true
                refreshMarkers()
            }

            map.setOnInfoWindowClickListener { marker ->
                val conflictId = markerConflicts[marker]

                if (conflictId != null) {
                    startActivity(
                        Intent(this, ConflictDetailActivity::class.java)
                            .putExtra("id", conflictId)
                    )
                    true
                } else {
                    false
                }
            }
        }
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        title = getString(R.string.globe_stats_title)

        refreshStats()
    }

    private val markerConflicts = mutableMapOf<Marker, Long>()

    private fun refreshMarkers() {
        val map = conflictMap ?: return
        if (!mapReady) return

        map.clear()
        markerConflicts.clear()

        ConflictStore.conflicts.forEach { conflict ->
            val lat = conflict.latitude
            val lon = conflict.longitude

            if (lat != null && lon != null && conflict.isValid()) {
                val marker = map.addMarker(
                    MarkerOptions()
                        .position(LatLng(lat, lon))
                        .title(conflict.name)
                        .snippet(conflict.severity)
                        .icon(
                            IconFactory.getInstance(this).fromBitmap(
                                createMarkerBitmap(
                                    getSeverityColor(conflict.severity)
                                )
                            )
                        )
                )

                markerConflicts[marker] = conflict.id
            }
        }
    }

    private fun refreshStats() {
        val total = ConflictStore.conflicts.size
        val active = ConflictStore.conflicts.count {
            it.status.equals("Active", ignoreCase = true)
        }
        val ceasefire = ConflictStore.conflicts.count {
            it.status.equals("Ceasefire", ignoreCase = true)
        }
        val ended = ConflictStore.conflicts.count {
            it.status.equals("Ended", ignoreCase = true)
        }

        findViewById<TextView>(R.id.totalText).text =
            getString(R.string.total_conflicts_label, total)

        findViewById<TextView>(R.id.activeText).text =
            "Active Conflicts: $active"

        findViewById<TextView>(R.id.ceasefireText).text =
            "Ceasefire Conflicts: $ceasefire"

        findViewById<TextView>(R.id.endedText).text =
            "Ended Conflicts: $ended"
    }

    private fun getSeverityColor(severity: String): Int {
        return when (severity.lowercase()) {
            "low" -> Color.parseColor("#22C55E")
            "medium" -> Color.parseColor("#EAB308")
            "high" -> Color.parseColor("#F97316")
            "critical" -> Color.parseColor("#DC2626")
            else -> Color.GRAY
        }
    }

    private fun createMarkerBitmap(color: Int): Bitmap {
        val bitmap = Bitmap.createBitmap(
            48, 48, Bitmap.Config.ARGB_8888
        )

        val canvas = Canvas(bitmap)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        paint.color = Color.WHITE
        canvas.drawCircle(24f, 24f, 23f, paint)

        paint.color = color
        canvas.drawCircle(24f, 24f, 19f, paint)

        return bitmap
    }
    private lateinit var mapView: MapView

    override fun onStart() {
        super.onStart()
        mapView.onStart()
    }

    override fun onResume() {
        super.onResume()
        mapView.onResume()

        ConflictStore.load(this)
        refreshMarkers()
        refreshStats()
    }

    override fun onPause() {
        mapView.onPause()
        super.onPause()
    }

    override fun onStop() {
        mapView.onStop()
        super.onStop()
    }

    override fun onDestroy() {
        mapView.onDestroy()
        super.onDestroy()
    }

    override fun onLowMemory() {
        super.onLowMemory()
        mapView.onLowMemory()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        mapView.onSaveInstanceState(outState)
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
