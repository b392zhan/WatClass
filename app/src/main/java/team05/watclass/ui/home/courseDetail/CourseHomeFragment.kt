package team05.watclass.ui.home.courseDetail

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import team05.watclass.R
import team05.watclass.databinding.FragmentCourseHomeBinding
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.database.*
import team05.watclass.model.CourseEvent

class CourseHomeFragment : Fragment() {

    private var _binding: FragmentCourseHomeBinding? = null
    private val binding get() = _binding!!
    private var courseId: String? = null
    private lateinit var database: DatabaseReference
    private lateinit var eventAdapter: CourseEventAdapter
    private val eventList = mutableListOf<CourseEvent>()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentCourseHomeBinding.inflate(inflater, container, false)

        // Retrieve courseId from arguments
        courseId = arguments?.getString("courseId")
        Log.d("CourseHomeFragment", "Received courseId: $courseId")

        // Initialize Firebase
        database = FirebaseDatabase.getInstance().getReference("courseEvents")

        // Setup RecyclerView
        setupRecyclerView()

        // Load events
        loadCourseEvents()

        // Set up FAB click listener to navigate to AddCourseEventFragment
        binding.fabAddEvent.setOnClickListener {
            navigateToAddCourseEvent()
        }

        return binding.root
    }

    private fun setupRecyclerView() {
        eventAdapter = CourseEventAdapter(eventList)
        binding.recyclerViewCourseEvents.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = eventAdapter
        }
    }

    private fun loadCourseEvents() {
        if (courseId == null) return

        database.orderByChild("courseId").equalTo(courseId).addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                eventList.clear()
                for (eventSnapshot in snapshot.children) {
                    val event = eventSnapshot.getValue(CourseEvent::class.java)
                    event?.let { eventList.add(it) }
                }
                eventAdapter.notifyDataSetChanged()
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e("CourseHomeFragment", "Failed to load events: ${error.message}")
            }
        })
    }

    private fun navigateToAddCourseEvent() {
        if (courseId != null) {
            val bundle = Bundle().apply {
                putString("courseId", courseId)
            }

            Log.d("CourseHomeFragment", "Navigating to AddCourseEventFragment with courseId: $courseId")

            try {
                val navController = requireParentFragment().findNavController()
                navController.navigate(R.id.action_courseDetailFragment_to_addCourseEventFragment, bundle)
            } catch (e: Exception) {
                Log.e("CourseHomeFragment", "Navigation error: ${e.message}")
            }
        } else {
            Log.e("CourseHomeFragment", "Error: courseId is null. Cannot add event.")
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
