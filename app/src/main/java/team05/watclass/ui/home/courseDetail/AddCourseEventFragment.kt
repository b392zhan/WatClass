package team05.watclass.ui.home.courseDetail

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.google.firebase.database.FirebaseDatabase
import team05.watclass.databinding.FragmentAddCourseEventBinding
import team05.watclass.model.CourseEvent
import java.text.SimpleDateFormat
import java.util.*

class AddCourseEventFragment : Fragment() {

    private var _binding: FragmentAddCourseEventBinding? = null
    private val binding get() = _binding!!
    private var courseId: String? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentAddCourseEventBinding.inflate(inflater, container, false)

        // Retrieve courseId
        courseId = arguments?.getString("courseId")

        setupEventTypeSpinner()
        setupClickListeners()

        return binding.root
    }

    private fun setupEventTypeSpinner() {
        val eventTypes = arrayOf("*Select Type*", "Lecture", "Exam", "Assignment", "Other")
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, eventTypes)
        binding.spinnerCourseEventType.adapter = adapter
    }

    private fun setupClickListeners() {
        binding.inputCourseStartDate.setOnClickListener { showDatePicker(binding.inputCourseStartDate) }
        binding.inputCourseStartTime.setOnClickListener { showTimePicker(binding.inputCourseStartTime) }
        binding.inputCourseEndDate.setOnClickListener { showDatePicker(binding.inputCourseEndDate) }
        binding.inputCourseEndTime.setOnClickListener { showTimePicker(binding.inputCourseEndTime) }
        binding.buttonCreateCourseEvent.setOnClickListener { createCourseEvent() }
    }

    private fun showDatePicker(editText: android.widget.EditText) {
        val calendar = Calendar.getInstance()
        DatePickerDialog(requireContext(), { _, year, month, dayOfMonth ->
            editText.setText("$year-${month + 1}-$dayOfMonth")
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show()
    }

    private fun showTimePicker(editText: android.widget.EditText) {
        val calendar = Calendar.getInstance()
        TimePickerDialog(requireContext(), { _, hour, minute ->
            editText.setText(String.format(Locale.getDefault(), "%02d:%02d", hour, minute))
        }, calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE), true).show()
    }

    private fun createCourseEvent() {
        val name = binding.inputCourseEventName.text.toString()
        val note = binding.inputCourseEventNote.text.toString()
        val eventType = binding.spinnerCourseEventType.selectedItem.toString().lowercase(Locale.ROOT)

        if (courseId == null || name.isEmpty() || eventType == "*select type*") {
            Toast.makeText(requireContext(), "Please fill all fields", Toast.LENGTH_SHORT).show()
            return
        }

        // Parse user input for start and end date/time
        val startDateText = binding.inputCourseStartDate.text.toString()
        val startTimeText = binding.inputCourseStartTime.text.toString()
        val endDateText = binding.inputCourseEndDate.text.toString()
        val endTimeText = binding.inputCourseEndTime.text.toString()

        val startMillis = convertToMillis(startDateText, startTimeText)
        val endMillis = convertToMillis(endDateText, endTimeText)

        if (startMillis == null || endMillis == null) {
            Toast.makeText(requireContext(), "Invalid date/time format", Toast.LENGTH_SHORT).show()
            return
        }

        // Check: End datetime should not be before start datetime
        if (endMillis < startMillis) {
            Toast.makeText(requireContext(), "End date/time cannot be earlier than start date/time.", Toast.LENGTH_LONG).show()
            return
        }

        val database = FirebaseDatabase.getInstance().reference
        val eventId = database.child("courseEvents").push().key ?: return
        val newEvent = CourseEvent(eventId, name, note, startMillis, endMillis, eventType, courseId!!)

        database.child("courseEvents").child(eventId).setValue(newEvent)
            .addOnSuccessListener {
                Toast.makeText(requireContext(), "Event added successfully!", Toast.LENGTH_SHORT).show()
                findNavController().popBackStack()
            }
    }


    private fun convertToMillis(dateStr: String, timeStr: String): Long? {
        return try {
            val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
            val fullDateStr = "$dateStr $timeStr"
            sdf.parse(fullDateStr)?.time
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }


    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
