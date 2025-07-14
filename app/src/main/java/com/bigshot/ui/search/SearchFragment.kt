package com.bigshot.ui.search

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.bigshot.databinding.FragmentSearchBinding
import com.bigshot.model.Property
import com.bigshot.ui.property.PropertyAdapter
import com.bigshot.viewmodel.PropertyViewModel

class SearchFragment : Fragment() {

    private var _binding: FragmentSearchBinding? = null
    private val binding get() = _binding!!
    
    private lateinit var propertyViewModel: PropertyViewModel
    private lateinit var searchAdapter: PropertyAdapter
    
    // Search filters
    private var minPrice: Double? = null
    private var maxPrice: Double? = null
    private var minBedrooms: Int? = null
    private var propertyType: String? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSearchBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        propertyViewModel = ViewModelProvider(requireActivity())[PropertyViewModel::class.java]
        
        setupRecyclerView()
        setupSearchBar()
        setupFilters()
        observeViewModel()
        
        // Initially load all properties
        propertyViewModel.loadAllProperties()
    }

    private fun setupRecyclerView() {
        searchAdapter = PropertyAdapter { property ->
            navigateToPropertyDetails(property)
        }
        
        binding.searchResultsRecyclerView.apply {
            adapter = searchAdapter
            layoutManager = LinearLayoutManager(context)
        }
    }

    private fun setupSearchBar() {
        // Handle search action
        binding.searchEditText.setOnEditorActionListener { textView, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                performSearch(textView.text.toString())
                true
            } else {
                false
            }
        }
        
        // Handle search icon click
        binding.searchInputLayout.setEndIconOnClickListener {
            performSearch(binding.searchEditText.text.toString())
        }
    }

    private fun setupFilters() {
        // Price filter
        binding.priceChip.setOnClickListener {
            // In a complete app, we would show a price range dialog
            showFilterToast("Price filter would be implemented here")
        }
        
        // Bedrooms filter
        binding.bedroomsChip.setOnClickListener {
            // In a complete app, we would show a bedrooms selector dialog
            showFilterToast("Bedrooms filter would be implemented here")
        }
        
        // Bathrooms filter
        binding.bathroomsChip.setOnClickListener {
            // In a complete app, we would show a bathrooms selector dialog
            showFilterToast("Bathrooms filter would be implemented here")
        }
        
        // Property type filter
        binding.propertyTypeChip.setOnClickListener {
            // In a complete app, we would show a property type selector dialog
            showFilterToast("Property type filter would be implemented here")
        }
    }

    private fun showFilterToast(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
    }

    private fun observeViewModel() {
        // Observe property list
        propertyViewModel.properties.observe(viewLifecycleOwner) { properties ->
            searchAdapter.submitList(properties)
            
            // Show/hide no results message
            if (properties.isEmpty()) {
                binding.noResultsTextView.visibility = View.VISIBLE
                binding.searchResultsRecyclerView.visibility = View.GONE
            } else {
                binding.noResultsTextView.visibility = View.GONE
                binding.searchResultsRecyclerView.visibility = View.VISIBLE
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

    private fun performSearch(query: String) {
        // In a complete app, we would implement search functionality here
        // For now, we'll just show a toast and reload all properties
        if (query.isNotEmpty()) {
            Toast.makeText(
                requireContext(),
                "Searching for: $query",
                Toast.LENGTH_SHORT
            ).show()
        }
        
        propertyViewModel.loadAllProperties()
    }

    private fun navigateToPropertyDetails(property: Property) {
        val action = SearchFragmentDirections.actionSearchFragmentToPropertyDetailsFragment(property.id)
        findNavController().navigate(action)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
