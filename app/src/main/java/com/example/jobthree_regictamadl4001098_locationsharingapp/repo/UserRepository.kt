package com.example.jobthree_regictamadl4001098_locationsharingapp.repo


import com.example.jobthree_regictamadl4001098_locationsharingapp.data.AppUser
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.QuerySnapshot
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class UserRepository(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    private val col = db.collection("AppUsers")

    suspend fun upsertUser(user: AppUser) {
        if (user.uid.isBlank()) return
        col.document(user.uid).set(user).await()
    }

    suspend fun getUser(uid: String): AppUser? {
        return col.document(uid).get().await().toObject(AppUser::class.java)
    }

    suspend fun updateDisplayName(uid: String, name: String) {
        col.document(uid).update("displayName", name).await()
    }

    suspend fun updateLocation(uid: String, lat: Double, lng: Double) {
        col.document(uid).update(mapOf("latitude" to lat, "longitude" to lng)).await()
    }

    fun allUsersFlow(): Flow<List<AppUser>> = callbackFlow {
        val reg = col.addSnapshotListener { snap: QuerySnapshot?, err ->
            if (err != null) {
                trySend(emptyList())
                return@addSnapshotListener
            }
            val list = snap?.documents?.mapNotNull { it.toObject(AppUser::class.java) } ?: emptyList()
            trySend(list)
        }
        awaitClose { reg.remove() }
    }
}