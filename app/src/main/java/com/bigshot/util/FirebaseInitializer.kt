package com.bigshot.util

import android.util.Log
import com.bigshot.repository.FirebaseRepository
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

/**
 * Utility class to initialize Firebase and create demo data
 */
object FirebaseInitializer {
    private const val TAG = "FirebaseInitializer"

    /**
     * Initialize Firebase and check if we need to create demo data
     */
    fun initializeFirebaseWithDemoData() {
        // Check if demo data exists
        CoroutineScope(Dispatchers.IO).launch {
            try {
                checkAndCreateDemoData()
            } catch (e: Exception) {
                Log.e(TAG, "Error initializing demo data: ${e.message}", e)
            }
        }
    }

    /**
     * Check if demo data exists, and create it if it doesn't
     */
    private suspend fun checkAndCreateDemoData() {
        val firestore = FirebaseFirestore.getInstance()
        
        try {
            // Check if agents collection exists and has documents
            val agentsSnapshot = firestore.collection("users")
                .whereEqualTo("isAgent", true)
                .limit(1)
                .get()
                .await()
                
            // Check if properties collection exists and has documents
            val propertiesSnapshot = firestore.collection("properties")
                .limit(1)
                .get()
                .await()
                
            // If both collections are empty, create demo data
            if (agentsSnapshot.isEmpty && propertiesSnapshot.isEmpty) {
                Log.d(TAG, "No existing data found, creating demo data")
                val repository = FirebaseRepository()
                DemoDataUtil.createAllDemoData(repository)
                Log.d(TAG, "Demo data created successfully")
            } else {
                Log.d(TAG, "Existing data found, skipping demo data creation")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error checking for existing data: ${e.message}", e)
            throw e
        }
    }
}
