package com.example.conflictglobe

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import org.maplibre.android.MapLibre
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.annotations.MarkerOptions
import org.maplibre.android.camera.CameraUpdateFactory

class LocationPickerActivity : AppCompatActivity() {

    private lateinit var mapView: MapView
    private var selectedLocation: LatLng? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        MapLibre.getInstance(this)
        setContentView(R.layout.activity_location_picker)

        title = "Select Location"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        mapView = findViewById(R.id.locationMapView)
        mapView.onCreate(savedInstanceState)

        val locationText = findViewById<TextView>(
            R.id.selectedLocationText
        )

        val confirmButton = findViewById<Button>(
            R.id.confirmLocationButton
        )

        mapView.getMapAsync { map ->
            map.setStyle(
                Style.Builder()
                    .fromUri("https://tiles.openfreemap.org/styles/liberty")
            ) {
                if (intent.hasExtra("latitude") &&
                    intent.hasExtra("longitude")
                ) {
                    val latitude = intent.getDoubleExtra("latitude", 0.0)
                    val longitude = intent.getDoubleExtra("longitude", 0.0)

                    val point = LatLng(latitude, longitude)

                    selectedLocation = point

                    map.addMarker(
                        MarkerOptions()
                            .position(point)
                            .title("Selected Location")
                    )

                    map.moveCamera(
                        CameraUpdateFactory.newLatLngZoom(point, 5.0)
                    )

                    locationText.text =
                        "Latitude: $latitude\nLongitude: $longitude"

                    confirmButton.isEnabled = true
                }

                map.addOnMapClickListener { point ->

                    selectedLocation = point

                    map.clear()

                    map.addMarker(
                        MarkerOptions()
                            .position(point)
                            .title("Selected Location")
                    )

                    locationText.text =
                        "Latitude: ${point.latitude}\nLongitude: ${point.longitude}"

                    confirmButton.isEnabled = true

                    true
                }
            }
        }

        confirmButton.setOnClickListener {
            selectedLocation?.let { location ->

                val result = Intent()
                    .putExtra("latitude", location.latitude)
                    .putExtra("longitude", location.longitude)

                setResult(RESULT_OK, result)
                finish()
            }
        }
    }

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
