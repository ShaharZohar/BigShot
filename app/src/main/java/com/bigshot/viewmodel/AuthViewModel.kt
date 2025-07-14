package com.bigshot.viewmodel

import android.net.Uri
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bigshot.model.User
import com.bigshot.repository.FirebaseRepository
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.launch

class AuthViewModel : ViewModel() {
    private val repository = FirebaseRepository()
    
    private val _currentUser = MutableLiveData<FirebaseUser?>()
    val currentUser: LiveData<FirebaseUser?> = _currentUser
    
    private val _userProfile = MutableLiveData<User?>()
    val userProfile: LiveData<User?> = _userProfile
    
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading
    
    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> = _errorMessage

    init {
        // Check if user is already logged in
        _currentUser.value = repository.getCurrentUser()
        if (_currentUser.value != null) {
            loadUserProfile()
        }
    }

    fun signIn(email: String, password: String) {
        _isLoading.value = true
        _errorMessage.value = null
        
        viewModelScope.launch {
            try {
                val user = repository.signIn(email, password)
                _currentUser.value = user
                if (user != null) {
                    loadUserProfile()
                } else {
                    _errorMessage.value = "Failed to sign in"
                }
            } catch (e: Exception) {
                _errorMessage.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun signUp(email: String, password: String, name: String, isAgent: Boolean) {
        _isLoading.value = true
        _errorMessage.value = null
        
        viewModelScope.launch {
            try {
                val user = repository.signUp(email, password, name, isAgent)
                _currentUser.value = user
                if (user != null) {
                    loadUserProfile()
                } else {
                    _errorMessage.value = "Failed to sign up"
                }
            } catch (e: Exception) {
                _errorMessage.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun signOut() {
        repository.signOut()
        _currentUser.value = null
        _userProfile.value = null
    }

    fun updateProfileImage(userId: String, imageUri: Uri, callback: (Boolean) -> Unit = {}) {
        _isLoading.value = true
        
        viewModelScope.launch {
            try {
                val imageUrl = repository.uploadProfileImage(userId, imageUri)
                
                // Update user profile with new image URL
                _userProfile.value?.let { currentProfile ->
                    val updatedProfile = currentProfile.copy(profileImageUrl = imageUrl)
                    repository.updateUserProfile(updatedProfile)
                    _userProfile.value = updatedProfile
                }
                
                callback(true)
            } catch (e: Exception) {
                _errorMessage.value = e.message
                callback(false)
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun clearErrorMessage() {
        _errorMessage.value = null
    }

    private fun loadUserProfile() {
        _currentUser.value?.let { user ->
            viewModelScope.launch {
                _isLoading.value = true
                try {
                    val profile = repository.getUserProfile(user.uid)
                    _userProfile.value = profile
                } catch (e: Exception) {
                    _errorMessage.value = e.message
                } finally {
                    _isLoading.value = false
                }
            }
        }
    }
}
