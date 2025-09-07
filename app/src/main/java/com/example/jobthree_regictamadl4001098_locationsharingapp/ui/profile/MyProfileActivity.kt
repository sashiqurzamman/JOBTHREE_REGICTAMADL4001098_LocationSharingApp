package com.example.jobthree_regictamadl4001098_locationsharingapp.ui.profile

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.jobthree_regictamadl4001098_locationsharingapp.R
import com.example.jobthree_regictamadl4001098_locationsharingapp.repo.AuthRepository
import com.example.jobthree_regictamadl4001098_locationsharingapp.repo.LocationRepository
import com.example.jobthree_regictamadl4001098_locationsharingapp.repo.UserRepository
import com.example.jobthree_regictamadl4001098_locationsharingapp.ui.util.PermissionUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MyProfileActivity : AppCompatActivity() {

    private val authRepo = AuthRepository()
    private val userRepo = UserRepository()
    private val locRepo = LocationRepository()

    private lateinit var tvEmail: TextView
    private lateinit var tvName: TextView
    private lateinit var tvLat: TextView
    private lateinit var tvLng: TextView
    private lateinit var etNewName: EditText
    private lateinit var btnUpdateName: Button
    private lateinit var btnRefreshLocation: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_my_profile)

        tvEmail = findViewById(R.id.tvEmail)
        tvName = findViewById(R.id.tvDisplayName)
        tvLat = findViewById(R.id.tvLat)
        tvLng = findViewById(R.id.tvLng)
        etNewName = findViewById(R.id.etNewName)
        btnUpdateName = findViewById(R.id.btnUpdateName)
        btnRefreshLocation = findViewById(R.id.btnRefreshLocation)

        val uid = authRepo.currentUid() ?: return
        tvEmail.text = "Email: ${authRepo.currentEmail()}"

        CoroutineScope(Dispatchers.Main).launch {
            val user = withContext(Dispatchers.IO) { userRepo.getUser(uid) }
            tvName.text = "Name: ${user?.displayName ?: "(No name set)"}"
            tvLat.text = "Latitude: ${user?.latitude ?: "-"}"
            tvLng.text = "Longitude: ${user?.longitude ?: "-"}"
        }

        btnUpdateName.setOnClickListener {
            val name = etNewName.text.toString().trim()
            if (name.isEmpty()) {
                Toast.makeText(this, "Enter a name", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            CoroutineScope(Dispatchers.Main).launch {
                withContext(Dispatchers.IO) { userRepo.updateDisplayName(uid, name) }
                tvName.text = "Name: $name"
                Toast.makeText(this@MyProfileActivity, "Updated!", Toast.LENGTH_SHORT).show()
            }
        }

        btnRefreshLocation.setOnClickListener {
            if (!PermissionUtils.hasLocationPermission(this)) {
                PermissionUtils.requestLocation(this)
                return@setOnClickListener
            }
            CoroutineScope(Dispatchers.Main).launch {
                val latLng = withContext(Dispatchers.IO) { locRepo.lastKnownLatLng(this@MyProfileActivity) }
                if (latLng != null) {
                    withContext(Dispatchers.IO) { userRepo.updateLocation(uid, latLng.first, latLng.second) }
                    tvLat.text = "Latitude: ${latLng.first}"
                    tvLng.text = "Longitude: ${latLng.second}"
                    Toast.makeText(this@MyProfileActivity, "Location saved.", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this@MyProfileActivity, "Couldn't get location.", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}