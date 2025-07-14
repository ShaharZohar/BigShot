package com.bigshot.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.bigshot.R
import com.bigshot.databinding.FragmentHomeBinding
import com.bigshot.model.Property
import com.bigshot.ui.property.PropertyAdapter
import com.bigshot.viewmodel.AuthViewModel
import com.bigshot.viewmodel.PropertyViewModel

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    
    private lateinit var authViewModel: AuthViewModel
    private lateinit var propertyViewModel: PropertyViewModel
    
    private lateinit var featuredAdapter: PropertyAdapter
    private lateinit var recentPropertiesAdapter: PropertyAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        // Initialize ViewModels
        authViewModel = ViewModelProvider(requireActivity())[AuthViewModel::class.java]
        propertyViewModel = ViewModelProvider(requireActivity())[PropertyViewModel::class.java]
        
        setupRecyclerViews()
        observeViewModel()
        
        // Load data
        propertyViewModel.loadFeaturedProperties()
        propertyViewModel.loadAllProperties()
    }

    private fun setupRecyclerViews() {
        // Featured properties (horizontal scroll)
        featuredAdapter = PropertyAdapter { property ->
            navigateToPropertyDetails(property)
        }
        binding.featuredRecyclerView.apply {
            adapter = featuredAdapter
            layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
        }
        
        // Recent properties (vertical list)
        recentPropertiesAdapter = PropertyAdapter { property ->
            navigateToPropertyDetails(property)
        }
        binding.recentPropertiesRecyclerView.apply {
            adapter = recentPropertiesAdapter
            layoutManager = LinearLayoutManager(context)
        }
    }

    private fun observeViewModel() {
        // Observe featured properties
        propertyViewModel.featuredProperties.observe(viewLifecycleOwner) { properties ->
            featuredAdapter.submitList(properties)
        }
        
        // Observe all properties
        propertyViewModel.properties.observe(viewLifecycleOwner) { properties ->
            recentPropertiesAdapter.submitList(properties)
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
        
        // Check if user is logged in
        authViewModel.currentUser.observe(viewLifecycleOwner) { user ->
            if (user == null) {
                findNavController().navigate(R.id.loginFragment)
            }
        }
    }

    private fun navigateToPropertyDetails(property: Property) {
        val action = HomeFragmentDirections.actionHomeFragmentToPropertyDetailsFragment(property.id)
        findNavController().navigate(action)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
