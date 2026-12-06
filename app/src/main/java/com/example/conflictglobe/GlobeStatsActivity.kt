package com.example.conflictglobe

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import org.maplibre.android.MapLibre
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style
import org.maplibre.android.annotations.MarkerOptions
import org.maplibre.android.geometry.LatLng

class GlobeStatsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        MapLibre.getInstance(this)

        setContentView(R.layout.activity_globe_stats)

        mapView = findViewById(R.id.mapView)
        mapView.onCreate(savedInstanceState)

        ConflictStore.load(this)

        mapView.getMapAsync { map ->
            map.setStyle(
                Style.Builder()
                    .fromUri("https://tiles.openfreemap.org/styles/liberty")
            ) {
                ConflictStore.conflicts.forEach { conflict ->
                    val lat = conflict.latitude
                    val lon = conflict.longitude

                    if (lat != null && lon != null && conflict.isValid()) {
                        map.addMarker(
                            MarkerOptions()
                                .position(LatLng(lat, lon))
                                .title(conflict.name)
                                .snippet(conflict.severity)
                        )
                    }
                }
            }
        }
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        title = getString(R.string.globe_stats_title)



        val total = ConflictStore.conflicts.size
        val active = ConflictStore.conflicts.count { it.status.equals("Active", ignoreCase = true) }
        val ceasefire = ConflictStore.conflicts.count { it.status.equals("Ceasefire", ignoreCase = true) }
        val ended = ConflictStore.conflicts.count { it.status.equals("Ended", ignoreCase = true) }

        findViewById<TextView>(R.id.totalText).text = getString(R.string.total_conflicts_label, total)
        findViewById<TextView>(R.id.activeText).text = "Active Conflicts: $active"
        findViewById<TextView>(R.id.ceasefireText).text = "Ceasefire Conflicts: $ceasefire"
        findViewById<TextView>(R.id.endedText).text = "Ended Conflicts: $ended"
    }

    private lateinit var mapView: MapView

    override fun onStart() {
        super.onStart()
        mapView.onStart()
    }

    override fun onResume() {
        super.onResume()
        mapView.onResume()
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
