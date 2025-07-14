package com.bigshot.viewmodel

import android.net.Uri
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bigshot.model.Property
import com.bigshot.model.User
import com.bigshot.repository.FirebaseRepository
import kotlinx.coroutines.launch

class PropertyViewModel : ViewModel() {
    private val repository = FirebaseRepository()
    
    private val _properties = MutableLiveData<List<Property>>()
    val properties: LiveData<List<Property>> = _properties
    
    private val _featuredProperties = MutableLiveData<List<Property>>()
    val featuredProperties: LiveData<List<Property>> = _featuredProperties
    
    private val _property = MutableLiveData<Property?>()
    val property: LiveData<Property?> = _property
    
    private val _agents = MutableLiveData<List<User>>()
    val agents: LiveData<List<User>> = _agents
    
    private val _agent = MutableLiveData<User?>()
    val agent: LiveData<User?> = _agent
    
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading
    
    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> = _errorMessage

    fun loadAllProperties() {
        _isLoading.value = true
        _errorMessage.value = null
        
        viewModelScope.launch {
            try {
                val propertyList = repository.getAllProperties()
                _properties.value = propertyList
            } catch (e: Exception) {
                _errorMessage.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun loadFeaturedProperties() {
        _isLoading.value = true
        
        viewModelScope.launch {
            try {
                val featuredList = repository.getFeaturedProperties()
                _featuredProperties.value = featuredList
            } catch (e: Exception) {
                _errorMessage.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun loadAgentProperties(agentId: String) {
        _isLoading.value = true
        
        viewModelScope.launch {
            try {
                val propertyList = repository.getAgentProperties(agentId)
                _properties.value = propertyList
            } catch (e: Exception) {
                _errorMessage.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun loadPropertyDetails(propertyId: String) {
        _isLoading.value = true
        
        viewModelScope.launch {
            try {
                val propertyDetails = repository.getPropertyById(propertyId)
                _property.value = propertyDetails
            } catch (e: Exception) {
                _errorMessage.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun saveProperty(property: Property, imageUris: List<Uri> = emptyList()) {
        _isLoading.value = true
        
        viewModelScope.launch {
            try {
                // First save the property to get the ID
                val propertyId = repository.saveProperty(property)
                
                // If there are new images, upload them
                if (imageUris.isNotEmpty()) {
                    val imageUrls = repository.uploadPropertyImages(propertyId, imageUris)
                    
                    // Update the property with new image URLs
                    val updatedProperty = property.copy(
                        id = propertyId,
                        images = if (property.images.isNotEmpty()) property.images + imageUrls else imageUrls
                    )
                    repository.saveProperty(updatedProperty)
                }
                
                // Refresh properties list
                loadAllProperties()
                
            } catch (e: Exception) {
                _errorMessage.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun deleteProperty(propertyId: String) {
        _isLoading.value = true
        
        viewModelScope.launch {
            try {
                repository.deleteProperty(propertyId)
                // Refresh the property list
                loadAllProperties()
            } catch (e: Exception) {
                _errorMessage.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun loadAllAgents() {
        _isLoading.value = true
        
        viewModelScope.launch {
            try {
                val agentList = repository.getAllAgents()
                _agents.value = agentList
            } catch (e: Exception) {
                _errorMessage.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    fun loadAgentInfo(agentId: String, callback: (User?) -> Unit = {}) {
        _isLoading.value = true
        
        viewModelScope.launch {
            try {
                val agent = repository.getUserProfile(agentId)
                _agent.value = agent
                callback(agent)
            } catch (e: Exception) {
                _errorMessage.value = e.message
                callback(null)
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun clearErrorMessage() {
        _errorMessage.value = null
    }
}
