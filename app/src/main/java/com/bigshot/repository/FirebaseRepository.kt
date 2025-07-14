package com.bigshot.repository

import android.net.Uri
import com.bigshot.model.Property
import com.bigshot.model.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.util.UUID

class FirebaseRepository {
    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()
    private val storage = FirebaseStorage.getInstance()

    // Authentication
    suspend fun signIn(email: String, password: String): FirebaseUser? {
        return withContext(Dispatchers.IO) {
            val result = auth.signInWithEmailAndPassword(email, password).await()
            result.user
        }
    }

    suspend fun signUp(email: String, password: String, name: String, isAgent: Boolean): FirebaseUser? {
        return withContext(Dispatchers.IO) {
            val result = auth.createUserWithEmailAndPassword(email, password).await()
            result.user?.let { user ->
                // Create user profile
                val userProfile = User(
                    id = user.uid,
                    name = name,
                    email = email,
                    isAgent = isAgent
                )
                saveUser(userProfile)
            }
            result.user
        }
    }

    fun signOut() {
        auth.signOut()
    }

    fun getCurrentUser(): FirebaseUser? {
        return auth.currentUser
    }

    // User Profile
    suspend fun getUserProfile(userId: String): User? {
        return withContext(Dispatchers.IO) {
            val document = firestore.collection("users").document(userId).get().await()
            document.toObject(User::class.java)
        }
    }

    suspend fun saveUser(user: User) {
        withContext(Dispatchers.IO) {
            firestore.collection("users").document(user.id).set(user).await()
        }
    }

    suspend fun updateUserProfile(user: User) {
        withContext(Dispatchers.IO) {
            firestore.collection("users").document(user.id).set(user).await()
        }
    }

    // Profile Image
    suspend fun uploadProfileImage(userId: String, imageUri: Uri): String {
        return withContext(Dispatchers.IO) {
            val ref = storage.reference.child("profile_images/$userId")
            ref.putFile(imageUri).await()
            ref.downloadUrl.await().toString()
        }
    }

    // Properties
    suspend fun getAllProperties(): List<Property> {
        return withContext(Dispatchers.IO) {
            val snapshot = firestore.collection("properties")
                .orderBy("datePosted", Query.Direction.DESCENDING)
                .get()
                .await()
            
            snapshot.documents.mapNotNull { it.toObject(Property::class.java) }
        }
    }

    suspend fun getFeaturedProperties(): List<Property> {
        return withContext(Dispatchers.IO) {
            val snapshot = firestore.collection("properties")
                .whereEqualTo("isFeatured", true)
                .get()
                .await()
            
            snapshot.documents.mapNotNull { it.toObject(Property::class.java) }
        }
    }

    suspend fun getAgentProperties(agentId: String): List<Property> {
        return withContext(Dispatchers.IO) {
            val snapshot = firestore.collection("properties")
                .whereEqualTo("agentId", agentId)
                .get()
                .await()
            
            snapshot.documents.mapNotNull { it.toObject(Property::class.java) }
        }
    }

    suspend fun getPropertyById(propertyId: String): Property? {
        return withContext(Dispatchers.IO) {
            val document = firestore.collection("properties").document(propertyId).get().await()
            document.toObject(Property::class.java)
        }
    }

    suspend fun saveProperty(property: Property): String {
        return withContext(Dispatchers.IO) {
            val propertyId = property.id.ifEmpty { UUID.randomUUID().toString() }
            val propertyWithId = if (property.id.isEmpty()) property.copy(id = propertyId) else property
            
            firestore.collection("properties").document(propertyId).set(propertyWithId).await()
            propertyId
        }
    }

    suspend fun uploadPropertyImages(propertyId: String, imageUris: List<Uri>): List<String> {
        return withContext(Dispatchers.IO) {
            imageUris.map { uri ->
                val imageName = UUID.randomUUID().toString()
                val ref = storage.reference.child("property_images/$propertyId/$imageName")
                ref.putFile(uri).await()
                ref.downloadUrl.await().toString()
            }
        }
    }

    suspend fun deleteProperty(propertyId: String) {
        withContext(Dispatchers.IO) {
            firestore.collection("properties").document(propertyId).delete().await()
        }
    }

    // Agents
    suspend fun getAllAgents(): List<User> {
        return withContext(Dispatchers.IO) {
            val snapshot = firestore.collection("users")
                .whereEqualTo("isAgent", true)
                .get()
                .await()
            
            snapshot.documents.mapNotNull { it.toObject(User::class.java) }
        }
    }
}
