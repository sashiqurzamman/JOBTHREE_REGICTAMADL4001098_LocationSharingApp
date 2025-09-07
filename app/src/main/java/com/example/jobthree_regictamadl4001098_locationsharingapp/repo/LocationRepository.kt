package com.example.jobthree_regictamadl4001098_locationsharingapp.repo

import android.annotation.SuppressLint
import android.content.Context
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.tasks.await

class LocationRepository {
    @SuppressLint("MissingPermission")
    suspend fun lastKnownLatLng(context: Context): Pair<Double, Double>? {
        val client = LocationServices.getFusedLocationProviderClient(context)
        val loc = client.lastLocation.await() ?: return null
        return Pair(loc.latitude, loc.longitude)
    }
}