package com.devpro.sneakerapp.feature.address.ui

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Geocoder
import android.os.Bundle
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import com.devpro.sneakerapp.R
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.material.button.MaterialButton
import org.osmdroid.api.IGeoPoint
import org.osmdroid.config.Configuration
import org.osmdroid.events.MapListener
import org.osmdroid.events.ScrollEvent
import org.osmdroid.events.ZoomEvent
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import java.util.Locale

class MapActivity : AppCompatActivity() {

    private lateinit var mapView: MapView
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var tvSelectedAddress: TextView
    private lateinit var btnConfirmLocation: MaterialButton
    private lateinit var fabMyLocation: com.google.android.material.floatingactionbutton.FloatingActionButton
    private lateinit var etSearchLocation: EditText
    private var currentAddress: String = ""
    private var currentLat: Double = 0.0
    private var currentLng: Double = 0.0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Khởi tạo cấu hình cho OSM (bắt buộc trước khi setContentView)
        Configuration.getInstance().load(applicationContext, getSharedPreferences("osmdroid", Context.MODE_PRIVATE))
        
        setContentView(R.layout.activity_map)

        mapView = findViewById(R.id.mapView)
        tvSelectedAddress = findViewById(R.id.tvSelectedAddress)
        btnConfirmLocation = findViewById(R.id.btnConfirmLocation)
        fabMyLocation = findViewById(R.id.fabMyLocation)
        etSearchLocation = findViewById(R.id.etSearchLocation)

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        setupMap()
        setupSearch()

        btnConfirmLocation.setOnClickListener {
            if (currentAddress.isNotEmpty()) {
                val intent = Intent()
                intent.putExtra("SELECTED_ADDRESS", currentAddress)
                intent.putExtra("SELECTED_LAT", currentLat)
                intent.putExtra("SELECTED_LNG", currentLng)
                setResult(RESULT_OK, intent)
                finish()
            } else {
                Toast.makeText(this, "Đang tải địa chỉ, vui lòng đợi!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupMap() {
        mapView.setMultiTouchControls(true)
        val mapController = mapView.controller
        mapController.setZoom(17.0)

        // Tọa độ mặc định: Trung tâm Hà Nội
        val defaultPoint = GeoPoint(21.028511, 105.804817)
        mapController.setCenter(defaultPoint)

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.ACCESS_FINE_LOCATION), 100)
            return
        }

        fusedLocationClient.getCurrentLocation(com.google.android.gms.location.Priority.PRIORITY_HIGH_ACCURACY, null).addOnSuccessListener { location ->
            if (location != null) {
                val currentPoint = GeoPoint(location.latitude, location.longitude)
                mapController.setCenter(currentPoint)
                getAddressFromGeoPoint(currentPoint)
            } else {
                getAddressFromGeoPoint(defaultPoint)
            }
        }.addOnFailureListener {
            getAddressFromGeoPoint(defaultPoint)
        }

        // Lắng nghe sự kiện kéo bản đồ
        mapView.addMapListener(object : MapListener {
            override fun onScroll(event: ScrollEvent?): Boolean {
                val mapCenter = mapView.mapCenter
                getAddressFromGeoPoint(GeoPoint(mapCenter.latitude, mapCenter.longitude))
                return true
            }

            override fun onZoom(event: ZoomEvent?): Boolean {
                return false
            }
        })

        fabMyLocation.setOnClickListener {
            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                fusedLocationClient.getCurrentLocation(com.google.android.gms.location.Priority.PRIORITY_HIGH_ACCURACY, null).addOnSuccessListener { location ->
                    if (location != null) {
                        val currentPoint = GeoPoint(location.latitude, location.longitude)
                        mapController.animateTo(currentPoint)
                        getAddressFromGeoPoint(currentPoint)
                        Toast.makeText(this, "Đã quay về vị trí hiện tại", Toast.LENGTH_SHORT).show()
                    }
                }
            } else {
                ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.ACCESS_FINE_LOCATION), 100)
            }
        }
    }

    private fun setupSearch() {
        etSearchLocation.setOnEditorActionListener { v, actionId, event ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                val locationName = etSearchLocation.text.toString().trim()
                if (locationName.isNotEmpty()) {
                    searchLocation(locationName)
                }
                // Ẩn bàn phím
                val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                imm.hideSoftInputFromWindow(v.windowToken, 0)
                true
            } else {
                false
            }
        }
    }

    private fun searchLocation(locationName: String) {
        try {
            val geocoder = Geocoder(this, Locale.getDefault())
            val addresses = geocoder.getFromLocationName(locationName, 1)
            
            if (!addresses.isNullOrEmpty()) {
                val address = addresses[0]
                val geoPoint = GeoPoint(address.latitude, address.longitude)
                mapView.controller.animateTo(geoPoint)
                getAddressFromGeoPoint(geoPoint)
            } else {
                Toast.makeText(this, "Không tìm thấy địa điểm này!", Toast.LENGTH_SHORT).show()
            }
        } catch (e: Exception) {
            Toast.makeText(this, "Lỗi tìm kiếm: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun getAddressFromGeoPoint(geoPoint: GeoPoint) {
        try {
            val geocoder = Geocoder(this, Locale.getDefault())
            val addresses = geocoder.getFromLocation(geoPoint.latitude, geoPoint.longitude, 1)

            if (!addresses.isNullOrEmpty()) {
                currentAddress = addresses[0].getAddressLine(0) ?: ""
                currentLat = geoPoint.latitude
                currentLng = geoPoint.longitude
                tvSelectedAddress.text = currentAddress
            }
        } catch (e: Exception) {
            tvSelectedAddress.text = "Không thể dịch tọa độ sang địa chỉ. Kéo kim lần nữa."
            currentAddress = ""
        }
    }

    override fun onResume() {
        super.onResume()
        mapView.onResume()
    }

    override fun onPause() {
        super.onPause()
        mapView.onPause()
    }
}