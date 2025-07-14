package com.bigshot.ui.agent

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.NavHostFragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.bigshot.R
import com.bigshot.databinding.FragmentAddEditPropertyBinding
import com.bigshot.model.Property
import com.bigshot.viewmodel.AuthViewModel
import com.bigshot.viewmodel.PropertyViewModel
import java.util.Date

class AddEditPropertyFragment : Fragment() {

    private var _binding: FragmentAddEditPropertyBinding? = null
    private val binding get() = _binding!!
    
    private lateinit var authViewModel: AuthViewModel
    private lateinit var propertyViewModel: PropertyViewModel
    
    // Get propertyId argument from the bundle directly
    private var propertyId: String? = null
    private var isEditMode = false
    private var currentProperty: Property? = null
    
    private val selectedImages = mutableListOf<Uri>()
    private lateinit var imagesAdapter: SelectedImagesAdapter
    
    private val getContent = registerForActivityResult(ActivityResultContracts.GetMultipleContents()) { uris ->
        if (uris.isNotEmpty()) {
            selectedImages.addAll(uris)
            imagesAdapter.notifyDataSetChanged()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAddEditPropertyBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        // Get the propertyId argument from the bundle
        arguments?.let {
            propertyId = it.getString("propertyId")
        }
        
        // Initialize ViewModels
        authViewModel = ViewModelProvider(requireActivity())[AuthViewModel::class.java]
        propertyViewModel = ViewModelProvider(requireActivity())[PropertyViewModel::class.java]
        
        // Setup toolbar and UI elements
        setupToolbar()
        setupImageRecyclerView()
        setupListeners()
        
        // Check if we're editing an existing property
        propertyId?.let { id ->
            isEditMode = true
            loadPropertyDetails(id)
        }
        
        // Observe ViewModel states
        observeViewModel()
    }

    private fun setupToolbar() {
        binding.toolbar.title = if (isEditMode) {
            getString(R.string.title_edit_property)
        } else {
            getString(R.string.title_add_property)
        }
        
        binding.toolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }
    }

    private fun setupImageRecyclerView() {
        imagesAdapter = SelectedImagesAdapter(selectedImages) { position ->
            // Remove image on click
            selectedImages.removeAt(position)
            imagesAdapter.notifyItemRemoved(position)
        }
        
        binding.selectedImagesRecyclerView.apply {
            adapter = imagesAdapter
            layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
        }
    }

    private fun setupListeners() {
        // Add images button
        binding.addImagesButton.setOnClickListener {
            getContent.launch("image/*")
        }
        
        // Save property button
        binding.saveButton.setOnClickListener {
            if (validateInputs()) {
                saveProperty()
            }
        }
    }

    private fun loadPropertyDetails(propertyId: String) {
        binding.progressBar.visibility = View.VISIBLE
        
        propertyViewModel.loadPropertyDetails(propertyId)
    }

    private fun observeViewModel() {
        // Observe property details for edit mode
        propertyViewModel.property.observe(viewLifecycleOwner) { property ->
            if (isEditMode && property != null) {
                currentProperty = property
                populateForm(property)
                binding.progressBar.visibility = View.GONE
            }
        }
        
        // Observe loading state
        propertyViewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        }
        
        // Observe errors
        propertyViewModel.errorMessage.observe(viewLifecycleOwner) { errorMessage ->
            errorMessage?.let {
                Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
                propertyViewModel.clearErrorMessage()
            }
        }
    }

    private fun populateForm(property: Property) {
        binding.apply {
            // Basic info
            titleEditText.setText(property.title)
            priceEditText.setText(property.price.toString())
            
            // Address
            addressEditText.setText(property.address)
            cityEditText.setText(property.city)
            stateEditText.setText(property.state)
            zipEditText.setText(property.zipCode)
            
            // Property details
            bedroomsEditText.setText(property.bedrooms.toString())
            bathroomsEditText.setText(property.bathrooms.toString())
            squareFeetEditText.setText(property.squareFeet.toString())
            lotSizeEditText.setText(property.lotSize.toString())
            yearBuiltEditText.setText(property.yearBuilt.toString())
            propertyTypeEditText.setText(property.propertyType)
            
            // Description and features
            descriptionEditText.setText(property.description)
            featuresEditText.setText(property.features.joinToString(", "))
            
            // Featured status
            featuredSwitch.isChecked = property.isFeatured
        }
    }

    private fun validateInputs(): Boolean {
        var isValid = true
        
        // Validate title
        if (binding.titleEditText.text.isNullOrEmpty()) {
            binding.titleInputLayout.error = getString(R.string.error_field_required)
            isValid = false
        } else {
            binding.titleInputLayout.error = null
        }
        
        // Validate price
        if (binding.priceEditText.text.isNullOrEmpty()) {
            binding.priceInputLayout.error = getString(R.string.error_field_required)
            isValid = false
        } else {
            binding.priceInputLayout.error = null
        }
        
        // Validate address fields
        if (binding.addressEditText.text.isNullOrEmpty()) {
            binding.addressInputLayout.error = getString(R.string.error_field_required)
            isValid = false
        } else {
            binding.addressInputLayout.error = null
        }
        
        if (binding.cityEditText.text.isNullOrEmpty()) {
            binding.cityInputLayout.error = getString(R.string.error_field_required)
            isValid = false
        } else {
            binding.cityInputLayout.error = null
        }
        
        if (binding.stateEditText.text.isNullOrEmpty()) {
            binding.stateInputLayout.error = getString(R.string.error_field_required)
            isValid = false
        } else {
            binding.stateInputLayout.error = null
        }
        
        // Validate property details
        if (binding.bedroomsEditText.text.isNullOrEmpty()) {
            binding.bedroomsInputLayout.error = getString(R.string.error_field_required)
            isValid = false
        } else {
            binding.bedroomsInputLayout.error = null
        }
        
        if (binding.bathroomsEditText.text.isNullOrEmpty()) {
            binding.bathroomsInputLayout.error = getString(R.string.error_field_required)
            isValid = false
        } else {
            binding.bathroomsInputLayout.error = null
        }
        
        if (binding.squareFeetEditText.text.isNullOrEmpty()) {
            binding.squareFeetInputLayout.error = getString(R.string.error_field_required)
            isValid = false
        } else {
            binding.squareFeetInputLayout.error = null
        }
        
        if (binding.propertyTypeEditText.text.isNullOrEmpty()) {
            binding.propertyTypeInputLayout.error = getString(R.string.error_field_required)
            isValid = false
        } else {
            binding.propertyTypeInputLayout.error = null
        }
        
        if (binding.descriptionEditText.text.isNullOrEmpty()) {
            binding.descriptionInputLayout.error = getString(R.string.error_field_required)
            isValid = false
        } else {
            binding.descriptionInputLayout.error = null
        }
        
        return isValid
    }

    private fun saveProperty() {
        val userId = authViewModel.currentUser.value?.uid ?: return
        
        // Parse input values
        val title = binding.titleEditText.text.toString().trim()
        val price = binding.priceEditText.text.toString().toDoubleOrNull() ?: 0.0
        val address = binding.addressEditText.text.toString().trim()
        val city = binding.cityEditText.text.toString().trim()
        val state = binding.stateEditText.text.toString().trim()
        val zipCode = binding.zipEditText.text.toString().trim()
        val bedrooms = binding.bedroomsEditText.text.toString().toIntOrNull() ?: 0
        val bathrooms = binding.bathroomsEditText.text.toString().toDoubleOrNull() ?: 0.0
        val squareFeet = binding.squareFeetEditText.text.toString().toIntOrNull() ?: 0
        val lotSize = binding.lotSizeEditText.text.toString().toDoubleOrNull() ?: 0.0
        val yearBuilt = binding.yearBuiltEditText.text.toString().toIntOrNull() ?: 0
        val propertyType = binding.propertyTypeEditText.text.toString().trim()
        val description = binding.descriptionEditText.text.toString().trim()
        val featuresText = binding.featuresEditText.text.toString().trim()
        val features = if (featuresText.isNotEmpty()) {
            featuresText.split(",").map { it.trim() }
        } else {
            emptyList()
        }
        val isFeatured = binding.featuredSwitch.isChecked
        
        // Create property object
        val property = if (isEditMode && currentProperty != null) {
            currentProperty!!.copy(
                title = title,
                description = description,
                price = price,
                address = address,
                city = city,
                state = state,
                zipCode = zipCode,
                bedrooms = bedrooms,
                bathrooms = bathrooms,
                squareFeet = squareFeet,
                lotSize = lotSize,
                yearBuilt = yearBuilt,
                propertyType = propertyType,
                features = features,
                isFeatured = isFeatured
            )
        } else {
            Property(
                title = title,
                description = description,
                price = price,
                address = address,
                city = city,
                state = state,
                zipCode = zipCode,
                bedrooms = bedrooms,
                bathrooms = bathrooms,
                squareFeet = squareFeet,
                lotSize = lotSize,
                yearBuilt = yearBuilt,
                propertyType = propertyType,
                features = features,
                agentId = userId,
                datePosted = Date().time,
                isFeatured = isFeatured
            )
        }
        
        // Save property and upload images
        propertyViewModel.saveProperty(property, selectedImages)
        
        // Show toast and navigate back
        Toast.makeText(
            requireContext(),
            getString(R.string.success_property_saved),
            Toast.LENGTH_SHORT
        ).show()
        
        findNavController().navigateUp()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
