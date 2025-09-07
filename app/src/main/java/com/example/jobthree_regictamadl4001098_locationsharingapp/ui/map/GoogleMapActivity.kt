package com.example.jobthree_regictamadl4001098_locationsharingapp.ui.map

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.jobthree_regictamadl4001098_locationsharingapp.R
import com.example.jobthree_regictamadl4001098_locationsharingapp.data.AppUser
import com.example.jobthree_regictamadl4001098_locationsharingapp.repo.UserRepository
import com.example.jobthree_regictamadl4001098_locationsharingapp.ui.util.PermissionUtils
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class GoogleMapActivity : AppCompatActivity() {

    private lateinit var map: GoogleMap
    private val userRepo = UserRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_google_map)

        val mapFragment = supportFragmentManager.findFragmentById(R.id.map) as SupportMapFragment
        mapFragment.getMapAsync { googleMap ->
            map = googleMap
            if (PermissionUtils.hasLocationPermission(this)) {
                map.isMyLocationEnabled = true
            }
            observeUsers()
        }
    }

    private fun observeUsers() {
        lifecycleScope.launch {
            userRepo.allUsersFlow().collectLatest { users ->
                map.clear()
                var firstLatLng: LatLng? = null
                users.forEach { u: AppUser ->
                    val lat = u.latitude
                    val lng = u.longitude
                    if (lat != null && lng != null) {
                        val pos = LatLng(lat, lng)
                        if (firstLatLng == null) firstLatLng = pos
                        val title = u.displayName ?: u.userEmail
                        map.addMarker(MarkerOptions().position(pos).title(title).snippet(u.userEmail))
                    }
                }
                firstLatLng?.let { map.moveCamera(CameraUpdateFactory.newLatLngZoom(it, 12f)) }
            }
        }
    }
}