package com.bigshot.ui.property

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.google.android.material.chip.Chip
import com.google.android.material.tabs.TabLayoutMediator
import com.bigshot.R
import com.bigshot.databinding.FragmentPropertyDetailsBinding
import com.bigshot.model.Property
import com.bigshot.model.User
import com.bigshot.viewmodel.PropertyViewModel
import coil.load
import java.text.NumberFormat
import java.util.Locale

class PropertyDetailsFragment : Fragment() {

    private var _binding: FragmentPropertyDetailsBinding? = null
    private val binding get() = _binding!!
    
    private lateinit var propertyViewModel: PropertyViewModel
    private val args: PropertyDetailsFragmentArgs by navArgs()
    
    private lateinit var imageAdapter: PropertyImageAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPropertyDetailsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        propertyViewModel = ViewModelProvider(requireActivity())[PropertyViewModel::class.java]
        
        setupToolbar()
        observeViewModel()
        
        // Load property details
        propertyViewModel.loadPropertyDetails(args.propertyId)
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }
    }

    private fun observeViewModel() {
        // Observe property details
        propertyViewModel.property.observe(viewLifecycleOwner) { property ->
            property?.let {
                displayPropertyDetails(it)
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

    private fun displayPropertyDetails(property: Property) {
        // Setup images
        setupImageViewPager(property)
        
        // Set basic info
        val formatter = NumberFormat.getCurrencyInstance(Locale.US)
        binding.priceTextView.text = formatter.format(property.price)
        binding.titleTextView.text = property.title
        binding.addressTextView.text = "${property.address}, ${property.city}, ${property.state} ${property.zipCode}"
        
        // Set details
        binding.bedroomsTextView.text = property.bedrooms.toString()
        binding.bathroomsTextView.text = property.bathrooms.toString()
        binding.areaTextView.text = "${property.squareFeet}"
        binding.yearBuiltTextView.text = property.yearBuilt.toString()
        
        // Description
        binding.descriptionTextView.text = property.description
        
        // Features
        setupFeatures(property)
        
        // Agent info
        loadAgentInfo(property.agentId)
    }

    private fun setupImageViewPager(property: Property) {
        imageAdapter = PropertyImageAdapter(property.images)
        binding.imageViewPager.adapter = imageAdapter
        
        // Setup tab dots for images
        TabLayoutMediator(binding.imageTabLayout, binding.imageViewPager) { tab, _ ->
            tab.view.setOnClickListener {
                binding.imageViewPager.currentItem = tab.position
            }
        }.attach()
    }

    private fun setupFeatures(property: Property) {
        binding.featuresChipGroup.removeAllViews()
        
        property.features.forEach { feature ->
            val chip = Chip(requireContext()).apply {
                text = feature
                isCheckable = false
            }
            binding.featuresChipGroup.addView(chip)
        }
    }

    private fun loadAgentInfo(agentId: String) {
        // Load agent info asynchronously
        propertyViewModel.loadAgentInfo(agentId) { agent ->
            displayAgentInfo(agent)
        }
    }

    private fun displayAgentInfo(agent: User?) {
        agent?.let {
            binding.agentNameTextView.text = it.name
            binding.agentPhoneTextView.text = it.phone
            
            // Load agent image
            if (it.profileImageUrl.isNotEmpty()) {
                // Use Coil to load the image
                binding.agentImageView.load(it.profileImageUrl) {
                    crossfade(true)
                    placeholder(R.drawable.ic_launcher_foreground)
                    error(R.drawable.ic_launcher_foreground)
                }
            }
            
            // Setup contact button
            binding.contactAgentButton.setOnClickListener { _ ->
                // Contact agent implementation
                Toast.makeText(requireContext(), "Contacting ${it.name}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
