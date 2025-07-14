package com.bigshot.util

import android.util.Log
import com.bigshot.model.Property
import com.bigshot.model.User
import com.bigshot.repository.FirebaseRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.*

/**
 * Utility class to generate demo data for the application
 */
object DemoDataUtil {
    private const val TAG = "DemoDataUtil"

    // Demo property images - these are placeholder URLs, in a real app these would point to actual images
    private val demoImages = listOf(
        "https://images.unsplash.com/photo-1580587771525-78b9dba3b914?w=800",
        "https://images.unsplash.com/photo-1583608205776-bfd35f0d9f83?w=800",
        "https://images.unsplash.com/photo-1568605114967-8130f3a36994?w=800",
        "https://images.unsplash.com/photo-1570129477492-45c003edd2be?w=800",
        "https://images.unsplash.com/photo-1600585154340-be6161a56a0c?w=800"
    )

    // Demo agent images
    private val agentImages = listOf(
        "https://images.unsplash.com/photo-1560250097-0b93528c311a?w=400",
        "https://images.unsplash.com/photo-1573496359142-b8d87734a5a2?w=400"
    )

    // Demo property types
    private val propertyTypes = listOf("House", "Apartment", "Condo", "Townhouse", "Land")

    // Demo features
    private val allFeatures = listOf(
        "Pool", "Garden", "Garage", "Balcony", "Fireplace", 
        "Air Conditioning", "Furnished", "Pets Allowed", "Security System",
        "Hardwood Floors", "Washer/Dryer", "Gym", "Elevator", "Parking"
    )

    // Demo cities
    private val cities = listOf(
        "New York", "Los Angeles", "Chicago", "Houston", "Phoenix",
        "Philadelphia", "San Antonio", "San Diego", "Dallas", "San Jose"
    )

    // Demo states
    private val states = listOf("NY", "CA", "IL", "TX", "AZ", "PA", "FL", "OH", "GA", "NC")

    /**
     * Creates demo agents in the database
     */
    suspend fun createDemoAgents(repository: FirebaseRepository): Boolean = withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "Starting demo agent creation...")
            
            val agent1 = User(
                id = "agent1",
                name = "John Smith",
                email = "john.smith@example.com",
                phone = "(555) 123-4567",
                profileImageUrl = agentImages[0],
                isAgent = true,
                bio = "Real estate professional with over 10 years of experience in residential properties."
            )

            val agent2 = User(
                id = "agent2",
                name = "Sarah Johnson",
                email = "sarah.johnson@example.com",
                phone = "(555) 987-6543",
                profileImageUrl = agentImages[1],
                isAgent = true,
                bio = "Specializing in luxury homes and investment properties with a focus on customer satisfaction."
            )

            repository.saveUser(agent1)
            repository.saveUser(agent2)
            Log.d(TAG, "Demo agents created successfully")
            true
        } catch (e: Exception) {
            Log.e(TAG, "Error creating demo agents: ${e.message}", e)
            false
        }
    }

    /**
     * Creates demo properties in the database
     */
    suspend fun createDemoProperties(repository: FirebaseRepository): Boolean = withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "Starting demo property creation...")
            
            val properties = listOf(
                Property(
                    id = "prop1",
                    title = "Luxurious Waterfront Villa",
                    description = "This stunning waterfront villa offers breathtaking views and " +
                            "modern amenities. Features include a spacious open floor plan, " +
                            "gourmet kitchen, and private dock. Perfect for entertaining and " +
                            "enjoying the sunset over the water.",
                    price = 1250000.0,
                    address = "123 Lakefront Dr",
                    city = cities[0],
                    state = states[0],
                    zipCode = "10001",
                    bedrooms = 4,
                    bathrooms = 3.5,
                    squareFeet = 3200,
                    lotSize = 0.5,
                    yearBuilt = 2015,
                    propertyType = propertyTypes[0],
                    images = listOf(demoImages[0], demoImages[1]),
                    features = listOf("Pool", "Waterfront", "Garage", "Fireplace", "Security System"),
                    agentId = "agent1",
                    datePosted = Date().time - 3 * 24 * 60 * 60 * 1000, // 3 days ago
                    latitude = 40.7128,
                    longitude = -74.0060,
                    isFeatured = true
                ),
                Property(
                    id = "prop2",
                    title = "Modern Downtown Apartment",
                    description = "Sleek, contemporary apartment in the heart of downtown. " +
                            "This unit features floor-to-ceiling windows, stainless steel appliances, " +
                            "and a private balcony with city views. Building amenities include a gym, " +
                            "rooftop terrace, and 24-hour concierge service.",
                    price = 650000.0,
                    address = "456 Urban Ave, Unit 12B",
                    city = cities[1],
                    state = states[1],
                    zipCode = "90001",
                    bedrooms = 2,
                    bathrooms = 2.0,
                    squareFeet = 1200,
                    lotSize = 0.0,
                    yearBuilt = 2020,
                    propertyType = propertyTypes[1],
                    images = listOf(demoImages[2], demoImages[3]),
                    features = listOf("Balcony", "Gym", "Elevator", "Air Conditioning", "Parking"),
                    agentId = "agent2",
                    datePosted = Date().time - 7 * 24 * 60 * 60 * 1000, // 7 days ago
                    latitude = 34.0522,
                    longitude = -118.2437,
                    isFeatured = true
                ),
                Property(
                    id = "prop3",
                    title = "Charming Suburban Home",
                    description = "Beautiful family home in a quiet suburban neighborhood. " +
                            "Features include a renovated kitchen, hardwood floors, and a large backyard. " +
                            "Close to excellent schools, parks, and shopping centers. Perfect for families " +
                            "looking for a peaceful community.",
                    price = 425000.0,
                    address = "789 Maple St",
                    city = cities[2],
                    state = states[2],
                    zipCode = "60001",
                    bedrooms = 3,
                    bathrooms = 2.5,
                    squareFeet = 2100,
                    lotSize = 0.25,
                    yearBuilt = 1995,
                    propertyType = propertyTypes[0],
                    images = listOf(demoImages[4], demoImages[0]),
                    features = listOf("Garden", "Garage", "Air Conditioning", "Hardwood Floors", "Washer/Dryer"),
                    agentId = "agent1",
                    datePosted = Date().time - 14 * 24 * 60 * 60 * 1000, // 14 days ago
                    latitude = 41.8781,
                    longitude = -87.6298,
                    isFeatured = false
                )
            )

            properties.forEach { property ->
                repository.saveProperty(property)
            }
            
            Log.d(TAG, "Demo properties created successfully")
            true
        } catch (e: Exception) {
            Log.e(TAG, "Error creating demo properties: ${e.message}", e)
            false
        }
    }

    /**
     * Creates all demo data including agents and properties
     */
    suspend fun createAllDemoData(repository: FirebaseRepository): Boolean = withContext(Dispatchers.IO) {
        try {
            // First check if demo data already exists to avoid duplication
            val dataExists = try {
                val existingProperties = repository.getPropertyById("prop1")
                existingProperties != null
            } catch (e: FirebaseFirestoreException) {
                Log.e(TAG, "Error checking for existing data: ${e.message}", e)
                false
            }

            if (dataExists) {
                Log.d(TAG, "Demo data already exists, skipping initialization")
                return@withContext true
            }

            Log.d(TAG, "Starting demo data initialization...")
            val agentsCreated = createDemoAgents(repository)
            val propertiesCreated = createDemoProperties(repository)
            
            val success = agentsCreated && propertiesCreated
            if (success) {
                Log.d(TAG, "All demo data initialized successfully")
            } else {
                Log.e(TAG, "Demo data initialization partially failed")
            }
            success
        } catch (e: Exception) {
            Log.e(TAG, "Error initializing demo data: ${e.message}", e)
            false
        }
    }
}
