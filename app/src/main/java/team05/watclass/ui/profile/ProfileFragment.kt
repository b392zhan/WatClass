package team05.watclass.ui.profile

import com.bumptech.glide.Glide
import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.content.Context
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.os.Build
import android.provider.MediaStore
import com.github.dhaval2404.imagepicker.ImagePicker
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import team05.watclass.R
import team05.watclass.databinding.FragmentProfileBinding
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.IOException

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!
    private val profileViewModel: ProfileViewModel by viewModels()  // Use ViewModel

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)

        // update UI
        profileViewModel.userName.observe(viewLifecycleOwner) { name ->
            binding.tvProfileName.text = name
        }

        profileViewModel.userEmail.observe(viewLifecycleOwner) { email ->
            binding.tvProfileEmail.text = email
        }

        // check auth state -> logout
        profileViewModel.isUserLoggedOut.observe(viewLifecycleOwner) { isLoggedOut ->
            if (isLoggedOut) {
                navigateToLoginScreen()
            }
        }

//        // Observe profile image URI
//        profileViewModel.profileImageUri.observe(viewLifecycleOwner) { imageUri ->
//            if (imageUri != null) {
//                Glide.with(this).load(imageUri).into(binding.ivProfilePic)
//            } else {
//                // Load default image if no image is set
//                // binding.ivProfilePic.setImageResource(R.drawable.default_profile)
//                binding.ivProfilePic.setImageResource(android.R.drawable.ic_menu_myplaces)
//            }
//        }

        // Observe profile image URI
        profileViewModel.profileImageUri.observe(viewLifecycleOwner) { imageUri ->
            if (imageUri != null) {
                Glide.with(this)
                    .load(imageUri)
                    .circleCrop()
                    .into(binding.ivProfilePic)
            } else {
                Glide.with(this)
                    .load(android.R.drawable.ic_menu_myplaces)
                    .circleCrop()
                    .into(binding.ivProfilePic)
            }
        }

        // Profile image click to select a new image
        binding.ivProfilePic.setOnClickListener {
            ImagePicker.with(this)
                .cropSquare()
                .compress(512) // Reduce image size
                .galleryOnly() // Choose from gallery only
                .maxResultSize(512, 512) // Set max resolution
                .start()
        }

        // logout button click
        binding.btnLogout.setOnClickListener {
            profileViewModel.logout()
        }

        return binding.root
    }

    private fun navigateToLoginScreen() {
        findNavController().navigate(R.id.action_profile_to_login)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (resultCode == Activity.RESULT_OK && data != null) {
            val uri: Uri = data.data!! // Selected image URI

            // Save the image locally
            val localUri = saveImageLocally(uri)

            // Update the ViewModel with the local URI
            profileViewModel.updateProfileImage(localUri)
        }
    }

    private fun saveImageLocally(uri: Uri): Uri {
        val context = requireContext()
        val userId = profileViewModel.getUserId() ?: "default_user"

        try {
            // Create a file in the app's private directory
            val outputFile = File(context.filesDir, "profile_${userId}.jpg")

            // Convert the URI to bitmap
            val bitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                ImageDecoder.decodeBitmap(ImageDecoder.createSource(context.contentResolver, uri))
            } else {
                @Suppress("DEPRECATION")
                MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
            }

            // Compress the bitmap and save to file
            val outputStream = FileOutputStream(outputFile)
            bitmap.compress(Bitmap.CompressFormat.JPEG, 85, outputStream)
            outputStream.flush()
            outputStream.close()

            // Save the file path to SharedPreferences
            val sharedPref = context.getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
            with(sharedPref.edit()) {
                putString("${userId}_profile_image", outputFile.absolutePath)
                apply()
            }

            // Return the URI of the saved file
            return Uri.fromFile(outputFile)

        } catch (e: IOException) {
            e.printStackTrace()
            return uri // Return the original URI if saving fails
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
