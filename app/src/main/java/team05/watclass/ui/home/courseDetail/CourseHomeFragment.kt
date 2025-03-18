package team05.watclass.ui.home.courseDetail

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import team05.watclass.R
import team05.watclass.databinding.FragmentCourseHomeBinding
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import team05.watclass.model.CourseEvent

class CourseHomeFragment : Fragment() {

    private var _binding: FragmentCourseHomeBinding? = null
    private val binding get() = _binding!!
    private var courseId: String? = null
    private lateinit var eventAdapter: CourseEventAdapter
    private lateinit var database: DatabaseReference
    private val eventsList = mutableListOf<CourseEvent>()


    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentCourseHomeBinding.inflate(inflater, container, false)

        // Retrieve courseId
        courseId = arguments?.getString("courseId")
        Log.d("CourseHomeFragment", "Received courseId: $courseId")

        database = FirebaseDatabase.getInstance().reference

        // Set up RecyclerView
        eventAdapter = CourseEventAdapter { event -> deleteEvent(event) }
        binding.recyclerCourseEvents.layoutManager = LinearLayoutManager(context)
        binding.recyclerCourseEvents.adapter = eventAdapter

        fetchCourseEvents()

        binding.fabAddEvent.setOnClickListener {
            navigateToAddCourseEvent()
        }

        return binding.root
    }

    private fun fetchCourseEvents() {
        val courseEventsRef = database.child("courseEvents").orderByChild("courseId").equalTo(courseId)

        courseEventsRef.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val events = snapshot.children.mapNotNull { it.getValue(CourseEvent::class.java) }
                eventAdapter.submitList(events)
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(requireContext(), "Error loading events: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun deleteEvent(event: CourseEvent) {
        if (courseId == null) return

        val eventRef = database.child("courseEvents").child(event.id)
        val courseRef = database.child("courses").child(courseId!!).child("events").child(event.id)

        eventRef.removeValue().addOnSuccessListener {
            courseRef.removeValue().addOnSuccessListener {
                Toast.makeText(requireContext(), "Event deleted successfully", Toast.LENGTH_SHORT).show()

                // Remove the event from the list & update UI immediately
                eventsList.remove(event)
                eventAdapter.submitList(eventsList.toList()) // Create a new list to trigger update
            }.addOnFailureListener {
                Toast.makeText(requireContext(), "Failed to remove from course", Toast.LENGTH_SHORT).show()
            }
        }.addOnFailureListener {
            Toast.makeText(requireContext(), "Failed to delete event", Toast.LENGTH_SHORT).show()
        }
    }


    private fun navigateToAddCourseEvent() {
        if (courseId != null) {
            val bundle = Bundle().apply {
                putString("courseId", courseId)
            }
            val navController = requireParentFragment().findNavController()
            navController.navigate(R.id.action_courseDetailFragment_to_addCourseEventFragment, bundle)
        } else {
            Log.e("CourseHomeFragment", "Error: courseId is null. Cannot add event.")
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
