package team05.watclass.ui.addevent

import android.R
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import team05.watclass.databinding.FragmentAddeventBinding
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import team05.watclass.ui.calendar.adapter.MyEvent
import java.util.TimeZone

class AddeventFragment : Fragment() {

    private var _binding: FragmentAddeventBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: AddeventViewModel
    private val calendar = Calendar.getInstance()
    private lateinit var eventTypeSpinner: Spinner

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        viewModel = ViewModelProvider(this).get(AddeventViewModel::class.java)
        _binding = FragmentAddeventBinding.inflate(inflater, container, false)

        eventTypeSpinner = binding.spinnerEventType
        setupEventTypeSpinner()  // setup dropdown menu

        binding.inputStartDate.setOnClickListener { showDatePicker(binding.inputStartDate) }
        binding.inputStartTime.setOnClickListener { showTimePicker(binding.inputStartTime) }
        binding.inputEndDate.setOnClickListener { showDatePicker(binding.inputEndDate) }
        binding.inputEndTime.setOnClickListener { showTimePicker(binding.inputEndTime) }
        binding.buttonCreateEvent.setOnClickListener { createEvent() }

        return binding.root
    }

    private fun setupEventTypeSpinner() {
        val eventTypes = arrayOf("*Select Type*","Meeting", "Assignment", "Other")
        val adapter = ArrayAdapter(requireContext(), R.layout.simple_spinner_dropdown_item, eventTypes)
        eventTypeSpinner.adapter = adapter

    }

    private fun showDatePicker(editText: EditText) {
        val calendar = Calendar.getInstance()
        DatePickerDialog(requireContext(), { _, year, month, dayOfMonth ->
            val date = "$year-${month + 1}-$dayOfMonth"
            editText.setText(date)
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show()
    }

    private fun showTimePicker(editText: EditText) {
        val calendar = Calendar.getInstance()
        TimePickerDialog(requireContext(), { _, hour, minute ->
            val time = String.format(Locale.getDefault(), "%02d:%02d", hour, minute)
            editText.setText(time)
        }, calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE), true).show()
    }


    private fun createEvent() {
        val name = binding.inputEventName.text.toString()
        val note = binding.inputEventNote.text.toString()
        val startDate = binding.inputStartDate.text.toString()
        val startTime = binding.inputStartTime.text.toString()
        val endDate = binding.inputEndDate.text.toString()
        val endTime = binding.inputEndTime.text.toString()
        val eventType = eventTypeSpinner.selectedItem.toString().lowercase(Locale.ROOT)

        if (eventType == "*select type*") {
            Toast.makeText(requireContext(), "Please select an event type", Toast.LENGTH_SHORT).show()
            return
        }
        if (name.isEmpty() || startDate == "Start Date" || startTime == "Start Time" || endDate == "End Date" || endTime == "End Time") {
            Toast.makeText(requireContext(), "Please fill all required fields", Toast.LENGTH_SHORT).show()
            return
        }

        val userId = FirebaseAuth.getInstance().currentUser?.uid
        if (userId != null) {
            val eventsRef = FirebaseDatabase.getInstance().getReference("events/$userId")
            val eventId = eventsRef.push().key ?: return

            val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).apply {
                timeZone = TimeZone.getDefault()
            }

            val startMillis = try {
                sdf.parse("$startDate $startTime")?.time
            } catch (e: Exception) {
                e.printStackTrace()
                null
            }

            val endMillis = try {
                sdf.parse("$endDate $endTime")?.time
            } catch (e: Exception) {
                e.printStackTrace()
                null
            }

            if (startMillis == null || endMillis == null) {
                Toast.makeText(requireContext(), "Invalid date/time format", Toast.LENGTH_SHORT).show()
                return
            }

            // Check: End must not be earlier than Start
            if (endMillis < startMillis) {
                Toast.makeText(requireContext(), "End date/time cannot be earlier than start date/time.", Toast.LENGTH_LONG).show()
                return
            }

            val newEvent = MyEvent(
                id = eventId.hashCode().toLong(),
                title = name,
                type = eventType,
                startTime = startMillis,
                endTime = endMillis,
                note = note
            )

            eventsRef.child(eventId).setValue(newEvent)
                .addOnSuccessListener {
                    Toast.makeText(requireContext(), "Event added successfully!", Toast.LENGTH_SHORT).show()
                    val navController = findNavController()
                    val bundle = Bundle().apply {
                        putBoolean("refresh_calendar", true)
                    }
                    navController.navigate(team05.watclass.R.id.action_add_event_to_calendar, bundle)
                }
                .addOnFailureListener {
                    Toast.makeText(requireContext(), "Failed to add event", Toast.LENGTH_SHORT).show()
                }
        }
    }


    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
