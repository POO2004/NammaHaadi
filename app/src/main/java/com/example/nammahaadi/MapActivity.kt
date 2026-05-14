package com.example.nammahaadi
import android.location.Geocoder
import androidx.appcompat.widget.SearchView
import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import com.google.android.gms.maps.model.Polyline
import com.google.android.gms.maps.model.PolylineOptions
import com.google.firebase.database.FirebaseDatabase
import java.util.ArrayList



class MapActivity : AppCompatActivity(), OnMapReadyCallback {

    lateinit var googleMap: GoogleMap

    var currentRoadColor = Color.GREEN

    lateinit var clickedPoints: ArrayList<LatLng>

    lateinit var roadPolylines: ArrayList<Polyline>

    val database = FirebaseDatabase.getInstance()

    val roadsRef = database.getReference("roads")

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_map)
        val mapSearch = findViewById<SearchView>(R.id.mapSearch)

        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.map) as SupportMapFragment

        mapFragment.getMapAsync(this)

        val btnSafe = findViewById<Button>(R.id.btnSafe)

        val btnFlooded = findViewById<Button>(R.id.btnFlooded)

        val btnMuddy = findViewById<Button>(R.id.btnMuddy)

        val btnUndo = findViewById<Button>(R.id.btnUndo)

        val btnClear = findViewById<Button>(R.id.btnClear)

        btnSafe.setOnClickListener {

            currentRoadColor = Color.GREEN

            Toast.makeText(
                this,
                "SAFE ROAD SELECTED",
                Toast.LENGTH_SHORT
            ).show()
        }

        btnFlooded.setOnClickListener {

            currentRoadColor = Color.RED

            Toast.makeText(
                this,
                "FLOODED ROAD DETECTED",
                Toast.LENGTH_SHORT
            ).show()
        }

        btnMuddy.setOnClickListener {

            currentRoadColor = Color.YELLOW

            Toast.makeText(
                this,
                "MUDDY ROAD AHEAD",
                Toast.LENGTH_SHORT
            ).show()
        }

        btnUndo.setOnClickListener {

            if (roadPolylines.isNotEmpty()) {

                roadPolylines.last().remove()

                roadPolylines.removeAt(
                    roadPolylines.size - 1
                )
            }
        }

        btnClear.setOnClickListener {

            googleMap.clear()

            roadPolylines.clear()

            clickedPoints.clear()
        }
        mapSearch.setOnQueryTextListener(object : SearchView.OnQueryTextListener {

            override fun onQueryTextSubmit(query: String?): Boolean {

                if (query != null) {

                    val geocoder = Geocoder(this@MapActivity)

                    val addressList = geocoder.getFromLocationName(query, 1)

                    if (!addressList.isNullOrEmpty()) {

                        val address = addressList[0]

                        val latLng = LatLng(
                            address.latitude,
                            address.longitude
                        )

                        googleMap.animateCamera(
                            CameraUpdateFactory.newLatLngZoom(latLng, 15f)
                        )

                        googleMap.addMarker(
                            MarkerOptions()
                                .position(latLng)
                                .title(query)
                        )
                    }
                }

                return false
            }

            override fun onQueryTextChange(newText: String?): Boolean {

                return false
            }
        })
    }

    override fun onMapReady(map: GoogleMap) {

        googleMap = map

        clickedPoints = ArrayList()

        roadPolylines = ArrayList()

        val bengaluru = LatLng(
            12.9716,
            77.5946
        )

        if (
            ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        ) {

            googleMap.isMyLocationEnabled = true

        } else {

            ActivityCompat.requestPermissions(
                this,
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION
                ),
                1
            )
        }

        googleMap.addMarker(
            MarkerOptions()
                .position(bengaluru)
                .title("Bengaluru")
        )

        googleMap.moveCamera(
            CameraUpdateFactory.newLatLngZoom(
                bengaluru,
                12f
            )
        )

        googleMap.uiSettings.isMyLocationButtonEnabled = true

        googleMap.setOnMapClickListener { latLng ->

            clickedPoints.add(latLng)

            val markerTitle = when (currentRoadColor) {

                Color.GREEN -> "SAFE ROAD"

                Color.RED -> "FLOODED ROAD"

                else -> "MUDDY ROAD"
            }

            googleMap.addMarker(
                MarkerOptions()
                    .position(latLng)
                    .title(markerTitle)
            )

            if (clickedPoints.size == 2) {

                val polyline = googleMap.addPolyline(

                    PolylineOptions()
                        .add(
                            clickedPoints[0],
                            clickedPoints[1]
                        )
                        .width(12f)
                        .color(currentRoadColor)
                )

                roadPolylines.add(polyline)

                val roadId = roadsRef.push().key

                val roadData = hashMapOf(

                    "startLat" to clickedPoints[0].latitude,

                    "startLng" to clickedPoints[0].longitude,

                    "endLat" to clickedPoints[1].latitude,

                    "endLng" to clickedPoints[1].longitude,

                    "status" to markerTitle
                )

                if (roadId != null) {

                    roadsRef
                        .child(roadId)
                        .setValue(roadData)
                }

                clickedPoints.clear()
            }
        }
    }
}