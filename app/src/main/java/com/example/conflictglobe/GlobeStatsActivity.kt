package com.example.conflictglobe

import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import org.maplibre.android.MapLibre
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.annotations.MarkerOptions
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.camera.CameraPosition
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Color
import org.maplibre.android.annotations.IconFactory
import android.content.Intent
import org.maplibre.android.annotations.Marker
import com.google.firebase.auth.FirebaseAuth

class GlobeStatsActivity : AppCompatActivity(), GlobeStatsView {

    private var conflictMap: MapLibreMap? = null
    private var mapReady = false
    private lateinit var presenter: GlobeStatsPresenter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        MapLibre.getInstance(this)

        setContentView(R.layout.activity_globe_stats)
        presenter = GlobeStatsPresenter(this)

        mapView = findViewById(R.id.mapView)
        mapView.onCreate(savedInstanceState)

        mapView.getMapAsync { map ->
            conflictMap = map

            val globeStyle = assets.open("globe_style.json")
                .bufferedReader()
                .use { it.readText() }

            map.setStyle(
                Style.Builder().fromJson(globeStyle)
            ) {
                map.cameraPosition = CameraPosition.Builder()
                    .target(LatLng(20.0, 0.0))
                    .zoom(1.0)
                    .build()

                map.uiSettings.isRotateGesturesEnabled = true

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

    override fun showStats(
        total: Int,
        active: Int,
        ceasefire: Int,
        ended: Int
    ) {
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

        loadConflicts()
    }

    private fun loadConflicts() {
        val uid = FirebaseAuth.getInstance().currentUser?.uid

        if (uid == null) {
            finish()
            return
        }

        ConflictStore.conflicts.clear()
        refreshMarkers()
        presenter.refreshStats(ConflictStore.conflicts)

        FirestoreConflictStore.load(
            context = applicationContext,
            onSuccess = { conflicts ->
                if (!isFinishing && !isDestroyed &&
                    FirebaseAuth.getInstance().currentUser?.uid == uid
                ) {
                    ConflictStore.conflicts.clear()
                    ConflictStore.conflicts.addAll(conflicts)

                    refreshMarkers()
                    presenter.refreshStats(ConflictStore.conflicts)
                }
            },
            onError = { message ->
                if (!isFinishing && !isDestroyed &&
                    FirebaseAuth.getInstance().currentUser?.uid == uid
                ) {
                    Toast.makeText(
                        this,
                        message,
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        )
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
