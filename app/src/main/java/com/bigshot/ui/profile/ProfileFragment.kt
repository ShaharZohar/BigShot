package com.bigshot.ui.profile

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
import coil.load
import com.bigshot.R
import com.bigshot.databinding.FragmentProfileBinding
import com.bigshot.model.User
import com.bigshot.viewmodel.AuthViewModel

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!
    
    private lateinit var authViewModel: AuthViewModel
    
    private val getContent = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let {
            uploadProfileImage(it)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        authViewModel = ViewModelProvider(requireActivity())[AuthViewModel::class.java]
        
        setupListeners()
        observeViewModel()
    }

    private fun setupListeners() {
        // Profile image change
        binding.changePhotoTextView.setOnClickListener {
            getContent.launch("image/*")
        }
        
        // Edit profile button
        binding.editProfileButton.setOnClickListener {
            // In a complete app, we would navigate to an edit profile screen
            Toast.makeText(
                requireContext(),
                "Edit profile functionality would be implemented here",
                Toast.LENGTH_SHORT
            ).show()
        }
        
        // Logout button
        binding.logoutButton.setOnClickListener {
            authViewModel.signOut()
            findNavController().navigate(R.id.loginFragment)
        }
    }

    private fun observeViewModel() {
        // Observe user profile
        authViewModel.userProfile.observe(viewLifecycleOwner) { user ->
            user?.let {
                displayUserProfile(it)
            }
        }
        
        // Observe loading state
        authViewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        }
        
        // Observe errors
        authViewModel.errorMessage.observe(viewLifecycleOwner) { errorMessage ->
            errorMessage?.let {
                Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
                authViewModel.clearErrorMessage()
            }
        }
    }

    private fun displayUserProfile(user: User) {
        binding.apply {
            nameTextView.text = user.name
            emailTextView.text = user.email
            phoneTextView.text = user.phone
            
            // Account type
            accountTypeTextView.text = if (user.isAgent) "Real Estate Agent" else "Customer"
            
            // Bio (only shown for agents)
            if (user.isAgent && user.bio.isNotEmpty()) {
                bioLabel.visibility = View.VISIBLE
                bioTextView.visibility = View.VISIBLE
                bioTextView.text = user.bio
            } else {
                bioLabel.visibility = View.GONE
                bioTextView.visibility = View.GONE
            }
            
            // Load profile image
            if (user.profileImageUrl.isNotEmpty()) {
                profileImageView.load(user.profileImageUrl) {
                    crossfade(true)
                    placeholder(R.drawable.ic_launcher_foreground)
                    error(R.drawable.ic_launcher_foreground)
                }
            } else {
                profileImageView.setImageResource(R.drawable.ic_launcher_foreground)
            }
        }
    }

    private fun uploadProfileImage(imageUri: Uri) {
        authViewModel.currentUser.value?.uid?.let { userId ->
            binding.progressBar.visibility = View.VISIBLE
            
            authViewModel.updateProfileImage(userId, imageUri) { success ->
                binding.progressBar.visibility = View.GONE
                
                if (success) {
                    Toast.makeText(
                        requireContext(),
                        "Profile image updated successfully",
                        Toast.LENGTH_SHORT
                    ).show()
                } else {
                    Toast.makeText(
                        requireContext(),
                        "Failed to update profile image",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
