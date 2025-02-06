package team05.watclass.ui.calendar

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.alamkanak.weekview.WeekView
import team05.watclass.databinding.FragmentCalendarBinding
import team05.watclass.ui.calendar.adapter.MyCustomSimpleAdapter
import team05.watclass.ui.calendar.adapter.MyEvent
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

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

        return binding.root
    }

    private fun setupWeekView() {
        val weekView: WeekView<MyEvent> = binding.weekView
        adapter = MyCustomSimpleAdapter()
        weekView.adapter = adapter
        weekView.scrollToTime(9, 0)

        // Set click listener for events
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
            databaseReference = FirebaseDatabase.getInstance().getReference("events/$userId")
            databaseReference.addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    events.clear()
                    for (childSnapshot in snapshot.children) {
                        val event = childSnapshot.getValue(MyEvent::class.java)
                        if (event != null) {
                            events.add(event)
                        }
                    }
                    adapter.submitList(events) // Submit updated events to the adapter
                }

                override fun onCancelled(error: DatabaseError) {
                    Toast.makeText(requireContext(), "Failed to load events: ${error.message}", Toast.LENGTH_SHORT).show()
                }
            })
        } else {
            Toast.makeText(requireContext(), "User not logged in", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}