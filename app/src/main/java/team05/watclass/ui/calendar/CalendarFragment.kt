package team05.watclass.ui.calendar

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.alamkanak.weekview.WeekView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import team05.watclass.R
import team05.watclass.databinding.FragmentCalendarBinding
import team05.watclass.ui.calendar.adapter.MyCustomSimpleAdapter
import team05.watclass.ui.calendar.adapter.MyEvent
import java.util.Calendar

class CalendarFragment : Fragment() {

    private var _binding: FragmentCalendarBinding? = null
    private val binding get() = _binding!!

    private lateinit var databaseReference: DatabaseReference
    private lateinit var adapter: MyCustomSimpleAdapter
    private val events = mutableListOf<MyEvent>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCalendarBinding.inflate(inflater, container, false)

        setupWeekView()
        setupNavigationButtons()
        observeFirebaseEvents()
        setupFabButton() // Add FAB button functionality
        //addTestEventsIfFirstVisit() //add test

        return binding.root
    }

    private fun setupFabButton() {
        //binding.fabAddEvent.visibility = View.VISIBLE // Force visibility
        binding.fabAddEvent.bringToFront()
        binding.fabAddEvent.setOnClickListener {
            //Toast.makeText(requireContext(), "FAB Clicked", Toast.LENGTH_SHORT).show()
            findNavController().navigate(R.id.action_calendar_to_add_event)
        }
    }

    private fun setupWeekView() {
        val weekView: WeekView = binding.weekView
        adapter = MyCustomSimpleAdapter()
        weekView.adapter = adapter
        weekView.scrollToTime(9, 0)

        adapter.onEventClick = { event, _ ->
            Toast.makeText(requireContext(), "Clicked: ${event.title}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setupNavigationButtons() {
        binding.prevWeekButton.setOnClickListener {
            binding.weekView.scrollToDate(binding.weekView.firstVisibleDate.apply {
                add(Calendar.DAY_OF_MONTH, -7)
            })
        }

        binding.nextWeekButton.setOnClickListener {
            binding.weekView.scrollToDate(binding.weekView.firstVisibleDate.apply {
                add(Calendar.DAY_OF_MONTH, 7)
            })
        }
    }

    private fun observeFirebaseEvents() {
        val userId = FirebaseAuth.getInstance().currentUser?.uid
        if (userId != null) {
            val userEventsRef = FirebaseDatabase.getInstance().getReference("events/$userId")
            userEventsRef.addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    events.clear()
                    for (childSnapshot in snapshot.children) {
                        val event = childSnapshot.getValue(MyEvent::class.java)
                        if (event != null) {
                            events.add(event)
                        }
                    }
                    adapter.submitList(events)
                }

                override fun onCancelled(error: DatabaseError) {
                    Toast.makeText(requireContext(), "Failed to load events: ${error.message}", Toast.LENGTH_SHORT).show()
                }
            })
        } else {
            Toast.makeText(requireContext(), "User not logged in", Toast.LENGTH_SHORT).show()
        }
    }

    // Not sure if we need this
    private fun addTestEventsIfFirstVisit() {
        val userId = FirebaseAuth.getInstance().currentUser?.uid
        if (userId != null) {
            val userEventsRef = FirebaseDatabase.getInstance().getReference("events/$userId")

            userEventsRef.get().addOnSuccessListener { snapshot ->
                if (!snapshot.exists()) {
                    val testEvent1 = MyEvent(
                        id = 1L,
                        title = "Test Class 1",
                        type = "class",
                        startTime = Calendar.getInstance().apply {
                            add(Calendar.DAY_OF_MONTH, 0)
                            set(Calendar.HOUR_OF_DAY, 10)
                            set(Calendar.MINUTE, 0)
                        }.timeInMillis,
                        endTime = Calendar.getInstance().apply {
                            add(Calendar.DAY_OF_MONTH, 0)
                            set(Calendar.HOUR_OF_DAY, 11)
                            set(Calendar.MINUTE, 0)
                        }.timeInMillis
                    )
                    val testEvent2 = MyEvent(
                        id = 2L,
                        title = "Test Meeting",
                        type = "meeting",
                        startTime = Calendar.getInstance().apply {
                            add(Calendar.DAY_OF_MONTH, 1)
                            set(Calendar.HOUR_OF_DAY, 14)
                            set(Calendar.MINUTE, 0)
                        }.timeInMillis,
                        endTime = Calendar.getInstance().apply {
                            add(Calendar.DAY_OF_MONTH, 1)
                            set(Calendar.HOUR_OF_DAY, 16)
                            set(Calendar.MINUTE, 0)
                        }.timeInMillis
                    )
                    val testEvent3 = MyEvent(
                        id = 3L,
                        title = "Test Class 2",
                        type = "class",
                        startTime = Calendar.getInstance().apply {
                            add(Calendar.DAY_OF_MONTH, 2)
                            set(Calendar.HOUR_OF_DAY, 10)
                            set(Calendar.MINUTE, 0)
                        }.timeInMillis,
                        endTime = Calendar.getInstance().apply {
                            add(Calendar.DAY_OF_MONTH, 2)
                            set(Calendar.HOUR_OF_DAY, 11)
                            set(Calendar.MINUTE, 0)
                        }.timeInMillis
                    )

                    // test events
                    userEventsRef.push().setValue(testEvent1)
                    userEventsRef.push().setValue(testEvent2)
                    userEventsRef.push().setValue(testEvent3)
                }
            }
        }
    }
    private fun deleteAllEvents() {
        val userId = FirebaseAuth.getInstance().currentUser?.uid
        if (userId != null) {
            val userEventsRef = FirebaseDatabase.getInstance().getReference("events/$userId")
            userEventsRef.removeValue()
                .addOnSuccessListener {
                    if (isAdded) {
                        Toast.makeText(
                            requireContext(),
                            "All events deleted successfully!",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
                .addOnFailureListener { e ->
                    if (isAdded) {
                        Toast.makeText(
                            requireContext(),
                            "Failed to delete events: ${e.message}",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
        }
    }
    override fun onStop() {
        super.onStop()
        deleteAllEvents()
    }


    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
