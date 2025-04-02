package team05.watclass.ui.signup

import android.os.Bundle
import android.util.Patterns
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import team05.watclass.R
import team05.watclass.databinding.FragmentSignupBinding
import team05.watclass.model.User

class SignupFragment : Fragment() {

    private var _binding: FragmentSignupBinding? = null
    private val binding get() = _binding!!
    private val viewModel: SignupViewModel by viewModels {
        SignupViewModelFactory(SignupRepository())
    }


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

        binding.btnCreateAccount.setOnClickListener {
            val firstName = binding.firstNameInput.text.toString().trim()
            val lastName = binding.lastNameInput.text.toString().trim()
            val email = binding.emailInput.text.toString().trim()
            val password = binding.passwordInput.text.toString().trim()
            val isInstructor = binding.checkboxInstructor.isChecked  // ✅ Check if user is signing up as instructor

            if (validateInput(firstName, lastName, email, password)) {
                binding.btnCreateAccount.isEnabled = false
                binding.btnCreateAccount.text = "Creating Account..."
                signUpUser(firstName, lastName, email, password, isInstructor)
            }
        }
    }

    private fun signUpUser(firstName: String, lastName: String, email: String, password: String, isInstructor: Boolean) {
        val userType = if (isInstructor) "instructor" else "student"  // ✅ Assign userType

        viewModel.registerUser(firstName, lastName, email, password, userType).observe(viewLifecycleOwner) { result ->
            if (result.isSuccess) {
                binding.btnCreateAccount.text = "Account Created!"
                findNavController().navigate(R.id.navigation_home)
            } else {
                binding.btnCreateAccount.isEnabled = true
                binding.btnCreateAccount.text = "Create Account"
                Toast.makeText(context, result.exceptionOrNull()?.message ?: "Sign-up failed", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun validateInput(firstName: String, lastName: String, email: String, password: String): Boolean {
        if (firstName.isEmpty() || lastName.isEmpty()) {
            Toast.makeText(context, "First and Last name cannot be empty", Toast.LENGTH_SHORT).show()
            return false
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Toast.makeText(context, "Invalid email format", Toast.LENGTH_SHORT).show()
            return false
        }
        if (!email.endsWith("@uwaterloo.ca")) {
            Toast.makeText(context, "Please use a UW email (@uwaterloo.ca)", Toast.LENGTH_SHORT).show()
            return false
        }
        if (password.length < 6) {
            Toast.makeText(context, "Password must be at least 6 characters", Toast.LENGTH_SHORT).show()
            return false
        }
        return true
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
