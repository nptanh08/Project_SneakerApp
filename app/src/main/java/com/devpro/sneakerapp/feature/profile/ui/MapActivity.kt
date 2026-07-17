package com.devpro.sneakerapp.feature.profile.ui

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Geocoder
import android.os.Bundle
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.databinding.DataBindingUtil
import com.devpro.sneakerapp.R
import com.devpro.sneakerapp.core.utils.Constants
import com.devpro.sneakerapp.databinding.ActivityMapBinding
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import org.osmdroid.config.Configuration
import org.osmdroid.events.MapListener
import org.osmdroid.events.ScrollEvent
import org.osmdroid.events.ZoomEvent
import org.osmdroid.util.GeoPoint
import java.util.Locale

class MapActivity : AppCompatActivity() {

    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private var currentAddress: String = ""
    private lateinit var binding: ActivityMapBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Khởi tạo cấu hình cho OSM
        Configuration.getInstance().load(applicationContext, getSharedPreferences("osmdroid", Context.MODE_PRIVATE))
        
        enableEdgeToEdge()
        binding = DataBindingUtil.setContentView(this, R.layout.activity_map)
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.mapView)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        setupMap()
        setupSearch()

        binding.btnConfirmLocation.setOnClickListener {
            if (currentAddress.isNotEmpty()) {
                val intent = Intent()
                intent.putExtra(Constants.SELECTED_ADDRESS, currentAddress)
                setResult(RESULT_OK, intent)
                finish()
            } else {
                Toast.makeText(this, "Đang tải địa chỉ, vui lòng đợi!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupMap() {
        binding.mapView.setMultiTouchControls(true)
        val mapController = binding.mapView.controller
        mapController.setZoom(17.0)

        // Tọa độ mặc định: Trung tâm Hà Nội
        val defaultPoint = GeoPoint(21.028511, 105.804817)
        mapController.setCenter(defaultPoint)

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.ACCESS_FINE_LOCATION), Constants.REQUEST_CODE_LOCATION)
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
        binding.mapView.addMapListener(object : MapListener {
            override fun onScroll(event: ScrollEvent?): Boolean {
                val mapCenter = binding.mapView.mapCenter
                getAddressFromGeoPoint(GeoPoint(mapCenter.latitude, mapCenter.longitude))
                return true
            }

            override fun onZoom(event: ZoomEvent?): Boolean {
                return false
            }
        })

        binding.fabMyLocation.setOnClickListener {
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
                ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.ACCESS_FINE_LOCATION), Constants.REQUEST_CODE_LOCATION)
            }
        }
    }

    private fun setupSearch() {
        val etSearchLocation = findViewById<EditText>(R.id.etSearchLocation)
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
                binding.mapView.controller.animateTo(geoPoint)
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
                binding.tvSelectedAddress.text = currentAddress
            }
        } catch (e: Exception) {
            binding.tvSelectedAddress.text = "Không thể dịch tọa độ sang địa chỉ. Kéo kim lần nữa."
            currentAddress = ""
        }
    }

    override fun onResume() {
        super.onResume()
        binding.mapView.onResume()
    }

    override fun onPause() {
        super.onPause()
        binding.mapView.onPause()
    }
}
