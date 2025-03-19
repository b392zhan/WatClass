package team05.watclass.ui.home.courseDetail

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.navigation.fragment.findNavController
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import team05.watclass.R
import team05.watclass.databinding.FragmentCourseHomeBinding
import team05.watclass.model.CourseEvent

class CourseHomeFragment : Fragment() {

    private var _binding: FragmentCourseHomeBinding? = null
    private val binding get() = _binding!!
    private var courseId: String? = null
    private lateinit var eventAdapter: CourseEventAdapter
    private lateinit var database: DatabaseReference
    private val eventsList = mutableListOf<CourseEvent>()
    private val userId = FirebaseAuth.getInstance().currentUser?.uid
    private var isInstructor = false // 🔹 Track user role

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentCourseHomeBinding.inflate(inflater, container, false)

        // 🔹 Hide FAB initially
        binding.fabAddEvent.visibility = View.GONE

        // Retrieve courseId
        courseId = arguments?.getString("courseId")
        Log.d("CourseHomeFragment", "Received courseId: $courseId")

        database = FirebaseDatabase.getInstance().reference

        checkIfUserIsInstructor() // 🔥 Fetch role first, then load UI

        binding.fabAddEvent.setOnClickListener {
            navigateToAddCourseEvent()
        }

        return binding.root
    }

    private fun checkIfUserIsInstructor() {
        if (userId == null) return

        database.child("users").child(userId).child("userType").get()
            .addOnSuccessListener { snapshot ->
                val userType = snapshot.getValue(String::class.java) ?: "student"
                isInstructor = (userType == "instructor")

                if (isInstructor) {
                    binding.fabAddEvent.visibility = View.VISIBLE // ✅ Show FAB only for instructors
                }

                setupRecyclerView() // ✅ Now that we have the role, load RecyclerView
                fetchCourseEvents() // ✅ Fetch events now
            }
            .addOnFailureListener {
                setupRecyclerView() // Still setup UI to avoid crashes
                fetchCourseEvents()
            }
    }

    private fun setupRecyclerView() {
        eventAdapter = CourseEventAdapter(isInstructor) { event -> deleteEvent(event) }
        binding.recyclerCourseEvents.layoutManager = LinearLayoutManager(context)
        binding.recyclerCourseEvents.adapter = eventAdapter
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
        if (courseId == null || !isInstructor) return // 🔹 Prevent unauthorized deletes

        val eventRef = database.child("courseEvents").child(event.id)
        val courseRef = database.child("courses").child(courseId!!).child("events").child(event.id)

        eventRef.removeValue().addOnSuccessListener {
            courseRef.removeValue().addOnSuccessListener {
                Toast.makeText(requireContext(), "Event deleted successfully", Toast.LENGTH_SHORT).show()
                eventsList.remove(event)
                eventAdapter.submitList(eventsList.toList())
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
            findNavController().navigate(R.id.action_courseDetailFragment_to_addCourseEventFragment, bundle)
        } else {
            Log.e("CourseHomeFragment", "Error: courseId is null. Cannot add event.")
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
