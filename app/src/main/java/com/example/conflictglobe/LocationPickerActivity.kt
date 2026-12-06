package com.example.conflictglobe

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.LocationManager
import android.os.Bundle
import android.os.CancellationSignal
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat
import org.maplibre.android.MapLibre
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.annotations.MarkerOptions
import org.maplibre.android.camera.CameraUpdateFactory

class LocationPickerActivity : AppCompatActivity() {

    private lateinit var mapView: MapView
    private var selectedLocation: LatLng? = null
    private var locationMap: MapLibreMap? = null
    private var locationCancellationSignal: CancellationSignal? = null

    private val locationPermissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { permissions ->

            val fineGranted =
                permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true

            val coarseGranted =
                permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true

            if (fineGranted || coarseGranted) {
                getCurrentLocation()
            } else {
                Toast.makeText(
                    this,
                    "Location permission denied",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

    private fun checkLocationPermission() {
        val fineGranted = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        val coarseGranted = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (fineGranted || coarseGranted) {
            getCurrentLocation()
        } else {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    private fun getCurrentLocation() {
        val map = locationMap ?: return

        val locationManager =
            getSystemService(LOCATION_SERVICE) as LocationManager

        val fineGranted = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        val coarseGranted = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (!fineGranted && !coarseGranted) return

        val provider = when {
            fineGranted && locationManager.isProviderEnabled(
                LocationManager.GPS_PROVIDER
            ) -> LocationManager.GPS_PROVIDER

            locationManager.isProviderEnabled(
                LocationManager.NETWORK_PROVIDER
            ) -> LocationManager.NETWORK_PROVIDER

            else -> {
                Toast.makeText(
                    this,
                    "Please enable location services",
                    Toast.LENGTH_SHORT
                ).show()
                return
            }
        }

        Toast.makeText(
            this,
            "Retrieving location...",
            Toast.LENGTH_SHORT
        ).show()

        locationCancellationSignal?.cancel()
        val signal = CancellationSignal()
        locationCancellationSignal = signal

        LocationManagerCompat.getCurrentLocation(
            locationManager,
            provider,
            signal,
            ContextCompat.getMainExecutor(this)
        ) { location ->

            if (isFinishing || isDestroyed) return@getCurrentLocation

            if (location != null) {
                val point = LatLng(
                    location.latitude,
                    location.longitude
                )

                selectedLocation = point

                map.clear()

                map.addMarker(
                    MarkerOptions()
                        .position(point)
                        .title("Current Location")
                )

                map.moveCamera(
                    CameraUpdateFactory.newLatLngZoom(point, 12.0)
                )

                findViewById<TextView>(
                    R.id.selectedLocationText
                ).text =
                    "Latitude: ${point.latitude}\nLongitude: ${point.longitude}"

                findViewById<Button>(
                    R.id.confirmLocationButton
                ).isEnabled = true

            } else {
                Toast.makeText(
                    this,
                    "Unable to retrieve location",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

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
            locationMap = map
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

        findViewById<Button>(R.id.currentLocationButton)
            .setOnClickListener {
                checkLocationPermission()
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
        locationCancellationSignal?.cancel()
        locationMap = null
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
