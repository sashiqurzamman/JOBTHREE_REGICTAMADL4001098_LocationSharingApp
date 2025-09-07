// app/src/main/java/com/example/jobthree_regictamadl4001098_locationsharingapp/MainActivity.kt
package com.example.jobthree_regictamadl4001098_locationsharingapp

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.jobthree_regictamadl4001098_locationsharingapp.ui.auth.AuthActivity

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Do NOT call setContentView(...) here.
        // Immediately go to AuthActivity and close MainActivity.
        startActivity(Intent(this, AuthActivity::class.java))
        finish()
    }
}
