package team05.watclass.ui.calendar

import android.app.AlertDialog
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

        adapter.onEventLongClick = { event ->
            showDeleteConfirmationDialog(event)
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

    private fun showDeleteConfirmationDialog(event: MyEvent) {
        AlertDialog.Builder(requireContext())
            .setTitle("Delete Event")
            .setMessage("Are you sure you want to delete this event?")
            .setPositiveButton("Delete") { _, _ ->
                deleteEventFromFirebase(event)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    // 从 Firebase 删除事件
    private fun deleteEventFromFirebase(event: MyEvent) {
        val userId = FirebaseAuth.getInstance().currentUser?.uid
        if (userId != null) {
            val userEventsRef = FirebaseDatabase.getInstance().getReference("events/$userId")

            userEventsRef.orderByChild("id").equalTo(event.id.toDouble()).get()
                .addOnSuccessListener { snapshot ->
                    for (child in snapshot.children) {
                        child.ref.removeValue().addOnSuccessListener {
                            Toast.makeText(requireContext(), "Event deleted", Toast.LENGTH_SHORT).show()
                        }.addOnFailureListener {
                            Toast.makeText(requireContext(), "Failed to delete event", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
                .addOnFailureListener {
                    Toast.makeText(requireContext(), "Error deleting event", Toast.LENGTH_SHORT).show()
                }
        }
    }

    override fun onStop() {
        super.onStop()
    }


    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
