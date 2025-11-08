package com.example.midtermtest.data

import com.example.midtermtest.models.UserModel
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await



class UserRepository {
    private val db = FirebaseFirestore.getInstance()
    private val usersRef = db.collection("users")

    suspend fun createUserProfile(user: UserModel) {
        usersRef.document(user.uid).set(user).await()
    }

    suspend fun getUserProfile(uid: String): UserModel? {
        val doc = usersRef.document(uid).get().await()
        return if (doc.exists()) doc.toObject(UserModel::class.java) else null
    }

    suspend fun setRole(uid: String, role: String) {
        usersRef.document(uid).update("role", role).await()
    }
}
