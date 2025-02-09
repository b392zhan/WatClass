package team05.watclass.ui.signup

import android.os.Bundle
import android.util.Patterns
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import team05.watclass.R
import team05.watclass.databinding.FragmentSignupBinding

class SignupFragment : Fragment() {

    private var _binding: FragmentSignupBinding? = null
    private val binding get() = _binding!!
    private lateinit var mAuth: FirebaseAuth
    private lateinit var database: DatabaseReference

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSignupBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Initialize Firebase Authentication & Realtime Database
        mAuth = FirebaseAuth.getInstance()
        database = FirebaseDatabase.getInstance().getReference("users")

        // Sign-Up button click
        binding.btnCreateAccount.setOnClickListener {
            val firstName = binding.firstNameInput.text.toString().trim()
            val lastName = binding.lastNameInput.text.toString().trim()
            val email = binding.emailInput.text.toString().trim()
            val password = binding.passwordInput.text.toString().trim()

            if (validateInput(firstName, lastName, email, password)) {
                binding.btnCreateAccount.isEnabled = false  // Disable button while signing up
                binding.btnCreateAccount.text = "Creating Account..." // UI Feedback
                registerUser(firstName, lastName, email, password)
            }
        }
    }

    // ✅ Improved Input Validation
    private fun validateInput(firstName: String, lastName: String, email: String, password: String): Boolean {
        if (firstName.isEmpty() || lastName.isEmpty()) {
            Toast.makeText(context, "First and Last name cannot be empty", Toast.LENGTH_SHORT).show()
            return false
        }
        if (!firstName.matches(Regex("^[A-Za-z]+( [A-Za-z]+)*$")) || !lastName.matches(Regex("^[A-Za-z]+( [A-Za-z]+)*$"))) {
            Toast.makeText(context, "Names must contain only letters and spaces (no numbers or special characters)", Toast.LENGTH_SHORT).show()
            return false
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Toast.makeText(context, "Invalid email format", Toast.LENGTH_SHORT).show()
            return false
        }
        if (!email.endsWith("@uwaterloo.ca")) { // school email
            Toast.makeText(context, "Please use a UW email (@uwaterloo.ca)", Toast.LENGTH_SHORT).show()
            return false
        }
        if (password.length < 6) {
            Toast.makeText(context, "Password must be at least 6 characters", Toast.LENGTH_SHORT).show()
            return false
        }
        return true
    }

    // ✅ Create new user with Firebase Authentication
    private fun registerUser(firstName: String, lastName: String, email: String, password: String) {
        mAuth.createUserWithEmailAndPassword(email, password).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                val user = mAuth.currentUser
                if (user != null) {
                    saveUserToRealtimeDatabase(user.uid, firstName, lastName, email)
                }
            } else {
                binding.btnCreateAccount.isEnabled = true
                binding.btnCreateAccount.text = "Create Account"
                Toast.makeText(context, task.exception?.message ?: "Sign-up failed", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // ✅ Store user details in Firebase Realtime Database
    private fun saveUserToRealtimeDatabase(userId: String, firstName: String, lastName: String, email: String) {
        val userMap = mapOf(
            "userId" to userId,
            "firstName" to firstName,
            "lastName" to lastName,
            "email" to email,
            "createdAt" to System.currentTimeMillis()
        )

        database.child(userId).setValue(userMap)
            .addOnSuccessListener {
                binding.btnCreateAccount.text = "Account Created!"
                findNavController().navigate(R.id.navigation_home)
            }
            .addOnFailureListener { e ->
                binding.btnCreateAccount.isEnabled = true
                binding.btnCreateAccount.text = "Create Account"
                Toast.makeText(context, "Failed to save user data: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
