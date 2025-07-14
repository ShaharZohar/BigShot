package com.bigshot.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Property(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val price: Double = 0.0,
    val address: String = "",
    val city: String = "",
    val state: String = "",
    val zipCode: String = "",
    val bedrooms: Int = 0,
    val bathrooms: Double = 0.0,
    val squareFeet: Int = 0,
    val lotSize: Double = 0.0,
    val yearBuilt: Int = 0,
    val propertyType: String = "",  // House, Apartment, Condo, etc.
    val images: List<String> = emptyList(),  // URLs to images
    val features: List<String> = emptyList(),  // Special features like "Pool", "Garden", etc.
    val agentId: String = "",  // ID of the agent who listed the property
    val datePosted: Long = 0,  // Timestamp
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val isFeatured: Boolean = false
) : Parcelable
