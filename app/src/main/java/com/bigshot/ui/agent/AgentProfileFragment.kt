package com.bigshot.ui.agent

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.LinearLayoutManager
import coil.load
import com.bigshot.R
import com.bigshot.databinding.FragmentAgentProfileBinding
import com.bigshot.model.User
import com.bigshot.ui.home.HomeFragmentDirections
import com.bigshot.ui.property.PropertyAdapter
import com.bigshot.viewmodel.PropertyViewModel

class AgentProfileFragment : Fragment() {

    private var _binding: FragmentAgentProfileBinding? = null
    private val binding get() = _binding!!
    
    private lateinit var propertyViewModel: PropertyViewModel
    private val args: AgentProfileFragmentArgs by navArgs()
    
    private lateinit var propertiesAdapter: PropertyAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAgentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        propertyViewModel = ViewModelProvider(requireActivity())[PropertyViewModel::class.java]
        
        setupToolbar()
        setupRecyclerView()
        observeViewModel()
        
        // Load agent data
        propertyViewModel.loadAgentInfo(args.agentId)
        propertyViewModel.loadAgentProperties(args.agentId)
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }
    }

    private fun setupRecyclerView() {
        propertiesAdapter = PropertyAdapter { property ->
            val action = AgentProfileFragmentDirections.actionAgentProfileFragmentToPropertyDetailsFragment(property.id)
            findNavController().navigate(action)
        }
        
        binding.propertiesRecyclerView.apply {
            adapter = propertiesAdapter
            layoutManager = LinearLayoutManager(context)
        }
    }

    private fun observeViewModel() {
        // Observe agent details
        propertyViewModel.agent.observe(viewLifecycleOwner) { agent ->
            agent?.let {
                displayAgentInfo(it)
            }
        }
        
        // Observe agent's properties
        propertyViewModel.properties.observe(viewLifecycleOwner) { properties ->
            propertiesAdapter.submitList(properties)
            
            // Show/hide no listings message
            if (properties.isEmpty()) {
                binding.noListingsTextView.visibility = View.VISIBLE
                binding.propertiesRecyclerView.visibility = View.GONE
            } else {
                binding.noListingsTextView.visibility = View.GONE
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

    private fun displayAgentInfo(agent: User) {
        // Set agent info
        binding.agentNameTextView.text = agent.name
        binding.agentEmailTextView.text = agent.email
        binding.agentPhoneTextView.text = agent.phone
        binding.agentBioTextView.text = agent.bio
        
        // Load agent image
        if (agent.profileImageUrl.isNotEmpty()) {
            binding.agentImageView.load(agent.profileImageUrl) {
                crossfade(true)
                placeholder(R.drawable.ic_launcher_foreground)
                error(R.drawable.ic_launcher_foreground)
            }
        }
        
        // Setup contact button
        binding.contactAgentButton.setOnClickListener {
            contactAgent(agent)
        }
    }
    
    private fun contactAgent(agent: User) {
        try {
            val intent = Intent(Intent.ACTION_DIAL).apply {
                data = Uri.parse("tel:${agent.phone}")
            }
            startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(
                requireContext(),
                "Couldn't initiate call: ${e.message}",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
