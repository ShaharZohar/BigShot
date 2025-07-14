package com.bigshot.ui.agent

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.bigshot.databinding.FragmentMyPropertiesBinding
import com.bigshot.model.Property
import com.bigshot.ui.property.PropertyAdapter
import com.bigshot.viewmodel.AuthViewModel
import com.bigshot.viewmodel.PropertyViewModel

class MyPropertiesFragment : Fragment() {

    private var _binding: FragmentMyPropertiesBinding? = null
    private val binding get() = _binding!!
    
    private lateinit var authViewModel: AuthViewModel
    private lateinit var propertyViewModel: PropertyViewModel
    
    private lateinit var propertiesAdapter: PropertyAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMyPropertiesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        authViewModel = ViewModelProvider(requireActivity())[AuthViewModel::class.java]
        propertyViewModel = ViewModelProvider(requireActivity())[PropertyViewModel::class.java]
        
        setupRecyclerView()
        setupListeners()
        observeViewModel()
        
        // Load the agent's properties
        loadAgentProperties()
    }

    private fun setupRecyclerView() {
        propertiesAdapter = PropertyAdapter { property ->
            // Navigate to property details when clicked
            val action = MyPropertiesFragmentDirections.actionMyPropertiesFragmentToPropertyDetailsFragment(property.id)
            findNavController().navigate(action)
        }
        
        binding.propertiesRecyclerView.apply {
            adapter = propertiesAdapter
            layoutManager = LinearLayoutManager(context)
        }
    }

    private fun setupListeners() {
        // Add property FAB
        binding.addPropertyFab.setOnClickListener {
            val action = MyPropertiesFragmentDirections.actionMyPropertiesFragmentToAddEditPropertyFragment(null)
            findNavController().navigate(action)
        }
    }

    private fun observeViewModel() {
        // Observe property list
        propertyViewModel.properties.observe(viewLifecycleOwner) { properties ->
            propertiesAdapter.submitList(properties)
            
            // Show/hide no properties message
            if (properties.isEmpty()) {
                binding.noPropertiesTextView.visibility = View.VISIBLE
                binding.propertiesRecyclerView.visibility = View.GONE
            } else {
                binding.noPropertiesTextView.visibility = View.GONE
                binding.propertiesRecyclerView.visibility = View.VISIBLE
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
    
    private fun loadAgentProperties() {
        val userId = authViewModel.currentUser.value?.uid
        if (userId != null) {
            propertyViewModel.loadAgentProperties(userId)
        } else {
            // Not logged in or not an agent
            Toast.makeText(
                requireContext(),
                "You must be logged in as an agent to view your properties",
                Toast.LENGTH_SHORT
            ).show()
            findNavController().navigateUp()
        }
    }
    
    override fun onResume() {
        super.onResume()
        // Refresh the properties list when returning to this fragment
        loadAgentProperties()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
