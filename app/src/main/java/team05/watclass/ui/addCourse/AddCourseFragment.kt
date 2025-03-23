package team05.watclass.ui.addCourse

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import team05.watclass.R
import team05.watclass.databinding.FragmentAddCourseBinding
import java.util.Calendar

class AddCourseFragment : Fragment() {

    private var _binding: FragmentAddCourseBinding? = null
    private val binding get() = _binding!!
    private val viewModel: AddCourseViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAddCourseBinding.inflate(inflater, container, false)

        // Date Picker Listeners
        binding.inputStartDate.setOnClickListener { showDatePicker(binding.inputStartDate) }
        binding.inputEndDate.setOnClickListener { showDatePicker(binding.inputEndDate) }

        // Handle "Create" button click
        binding.buttonCreateCourse.setOnClickListener {
            val courseId = binding.inputCourseId.text.toString().trim()
            val courseCode = binding.inputCourseCode.text.toString().trim()
            val courseName = binding.inputCourseName.text.toString().trim()
            val startDate = binding.inputStartDate.text.toString().trim()
            val endDate = binding.inputEndDate.text.toString().trim()

            if (validateInput(courseId, courseCode, courseName, startDate, endDate)) {
                binding.buttonCreateCourse.isEnabled = false
                binding.buttonCreateCourse.text = "Adding Course..."
                saveCourse(courseId, courseCode, courseName, startDate, endDate)
            }
        }

        return binding.root
    }

    private fun showDatePicker(editText: EditText) {
        val calendar = Calendar.getInstance()
        DatePickerDialog(requireContext(), { _, year, month, dayOfMonth ->
            val date = "$year-${month + 1}-$dayOfMonth"
            editText.setText(date)
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show()
    }

    private fun validateInput(courseId: String, courseCode: String, courseName: String, startDate: String, endDate: String): Boolean {
        if (courseId.isEmpty() || courseCode.isEmpty() || courseName.isEmpty()) {
            Toast.makeText(context, "All fields are required", Toast.LENGTH_SHORT).show()
            return false
        }
        if (startDate.isEmpty() || endDate.isEmpty()) {
            Toast.makeText(context, "Select valid dates", Toast.LENGTH_SHORT).show()
            return false
        }

        // Check: End date should not be earlier than start date
        try {
            val sdf = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
            val start = sdf.parse(startDate)
            val end = sdf.parse(endDate)

            if (start != null && end != null && end.before(start)) {
                Toast.makeText(context, "End date cannot be earlier than start date", Toast.LENGTH_LONG).show()
                return false
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "Invalid date format", Toast.LENGTH_SHORT).show()
            return false
        }

        return true
    }


    private fun saveCourse(courseId: String, courseCode: String, courseName: String, startDate: String, endDate: String) {
        viewModel.addCourse(courseId, courseCode, courseName, startDate, endDate)
            .observe(viewLifecycleOwner) { result ->
                if (result.isSuccess) {
                    binding.buttonCreateCourse.text = "Course Added!"
                    findNavController().navigate(R.id.navigation_home)
                } else {
                    binding.buttonCreateCourse.isEnabled = true
                    binding.buttonCreateCourse.text = "Create"
                    Toast.makeText(context, result.exceptionOrNull()?.message ?: "Failed to add course", Toast.LENGTH_SHORT).show()
                }
            }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
