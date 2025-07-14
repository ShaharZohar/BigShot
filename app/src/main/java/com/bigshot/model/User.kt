package com.bigshot.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class User(
    val id: String = "",
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val profileImageUrl: String = "",
    val isAgent: Boolean = false,
    val bio: String = "",
    val listings: List<String> = emptyList()  // IDs of properties listed by this agent
) : Parcelable
