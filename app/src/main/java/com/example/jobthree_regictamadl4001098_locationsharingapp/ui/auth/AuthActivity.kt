package com.example.jobthree_regictamadl4001098_locationsharingapp.ui.auth

import android.content.Intent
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
import com.example.jobthree_regictamadl4001098_locationsharingapp.data.AppUser
import com.example.jobthree_regictamadl4001098_locationsharingapp.repo.AuthRepository
import com.example.jobthree_regictamadl4001098_locationsharingapp.repo.LocationRepository
import com.example.jobthree_regictamadl4001098_locationsharingapp.repo.UserRepository
import com.example.jobthree_regictamadl4001098_locationsharingapp.ui.friends.FriendListActivity
import com.example.jobthree_regictamadl4001098_locationsharingapp.ui.util.PermissionUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AuthActivity : AppCompatActivity() {

    private val authRepo = AuthRepository()
    private val userRepo = UserRepository()
    private val locRepo = LocationRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_auth)

        // Already logged in? Go straight to list
        if (authRepo.isLoggedIn()) {
            goToFriends()
            return
        }

        val etEmail: EditText = findViewById(R.id.etEmail)
        val etPassword: EditText = findViewById(R.id.etPassword)
        val tvStatus: TextView = findViewById(R.id.tvAuthStatus)
        val btnLogin: Button = findViewById(R.id.btnLogin)
        val btnRegister: Button = findViewById(R.id.btnRegister)

        btnRegister.setOnClickListener {
            val email = etEmail.text.toString().trim()
            val pass = etPassword.text.toString().trim()
            if (email.isEmpty() || pass.length < 6) {
                Toast.makeText(this, "Enter valid email & 6+ char password", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            CoroutineScope(Dispatchers.Main).launch {
                tvStatus.text = "Registering..."
                try {
                    withContext(Dispatchers.IO) { authRepo.register(email, pass) }
                    saveUserWithLocation()
                } catch (e: Exception) {
                    tvStatus.text = e.message
                }
            }
        }

        btnLogin.setOnClickListener {
            val email = etEmail.text.toString().trim()
            val pass = etPassword.text.toString().trim()
            if (email.isEmpty() || pass.length < 6) {
                Toast.makeText(this, "Enter valid email & 6+ char password", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            CoroutineScope(Dispatchers.Main).launch {
                tvStatus.text = "Logging in..."
                try {
                    withContext(Dispatchers.IO) { authRepo.login(email, pass) }
                    saveUserWithLocation()
                } catch (e: Exception) {
                    tvStatus.text = e.message
                }
            }
        }
    }

    private fun saveUserWithLocation() {
        if (!PermissionUtils.hasLocationPermission(this)) {
            PermissionUtils.requestLocation(this)
            Toast.makeText(this, "Please grant location permission, then press Login/Register again.", Toast.LENGTH_LONG).show()
            return
        }
        CoroutineScope(Dispatchers.Main).launch {
            val uid = authRepo.currentUid() ?: return@launch
            val email = authRepo.currentEmail() ?: ""
            val latLng = withContext(Dispatchers.IO) { locRepo.lastKnownLatLng(this@AuthActivity) }
            val user = AppUser(
                uid = uid,
                userEmail = email,
                displayName = null,
                latitude = latLng?.first,
                longitude = latLng?.second
            )
            try {
                withContext(Dispatchers.IO) { userRepo.upsertUser(user) }
                goToFriends()
            } catch (e: Exception) {
                Toast.makeText(this@AuthActivity, "Failed to save user: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun goToFriends() {
        startActivity(Intent(this, FriendListActivity::class.java))
        finish()
    }
}