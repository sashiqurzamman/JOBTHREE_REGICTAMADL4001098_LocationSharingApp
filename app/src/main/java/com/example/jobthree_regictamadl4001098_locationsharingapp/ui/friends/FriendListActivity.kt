package com.example.jobthree_regictamadl4001098_locationsharingapp.ui.friends

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.appcompat.widget.Toolbar
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.jobthree_regictamadl4001098_locationsharingapp.R
import com.example.jobthree_regictamadl4001098_locationsharingapp.data.AppUser
import com.example.jobthree_regictamadl4001098_locationsharingapp.repo.AuthRepository
import com.example.jobthree_regictamadl4001098_locationsharingapp.repo.UserRepository
import com.example.jobthree_regictamadl4001098_locationsharingapp.ui.auth.AuthActivity
import com.example.jobthree_regictamadl4001098_locationsharingapp.ui.map.GoogleMapActivity
import com.example.jobthree_regictamadl4001098_locationsharingapp.ui.profile.MyProfileActivity
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class FriendListActivity : AppCompatActivity() {

    private val userRepo = UserRepository()
    private val authRepo = AuthRepository()
    private lateinit var adapter: UserAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_friend_list)

        val toolbar: Toolbar = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.title = getString(R.string.friends_list_title)

        adapter = UserAdapter()
        val rv: RecyclerView = findViewById(R.id.rvUsers)
        rv.layoutManager = LinearLayoutManager(this)
        rv.adapter = adapter

        lifecycleScope.launch {
            userRepo.allUsersFlow().collectLatest { list: List<AppUser> ->
                adapter.submit(list)
            }
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_friends, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_profile -> { startActivity(Intent(this, MyProfileActivity::class.java)); true }
            R.id.action_map -> { startActivity(Intent(this, GoogleMapActivity::class.java)); true }
            R.id.action_toggle_theme -> {
                val current = AppCompatDelegate.getDefaultNightMode()
                AppCompatDelegate.setDefaultNightMode(
                    if (current == AppCompatDelegate.MODE_NIGHT_YES)
                        AppCompatDelegate.MODE_NIGHT_NO
                    else
                        AppCompatDelegate.MODE_NIGHT_YES
                )
                true
            }
            R.id.action_logout -> {
                authRepo.logout()
                startActivity(Intent(this, AuthActivity::class.java))
                finish()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}
