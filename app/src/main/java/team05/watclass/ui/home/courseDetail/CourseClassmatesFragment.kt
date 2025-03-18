package team05.watclass.ui.home.courseDetail

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.database.*
import team05.watclass.databinding.FragmentCourseClassmatesBinding
import team05.watclass.model.Course
import team05.watclass.model.User

class CourseClassmatesFragment : Fragment() {

    private var _binding: FragmentCourseClassmatesBinding? = null
    private val binding get() = _binding!!
    private var courseId: String? = null
    private lateinit var database: DatabaseReference
    private val classmatesList = mutableListOf<User>()
    private lateinit var adapter: ClassmateAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentCourseClassmatesBinding.inflate(inflater, container, false)

        // Retrieve courseId
        courseId = arguments?.getString("courseId")

        // Initialize Firebase
        database = FirebaseDatabase.getInstance().reference

        setupRecyclerView()
        fetchClassmates()

        return binding.root
    }

    private fun setupRecyclerView() {
        adapter = ClassmateAdapter(classmatesList)
        binding.recyclerViewClassmates.layoutManager = LinearLayoutManager(context)
        binding.recyclerViewClassmates.adapter = adapter
    }

    private fun fetchClassmates() {
        if (courseId == null) return

        val courseRef = database.child("courses").child(courseId!!)

        courseRef.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val course = snapshot.getValue(Course::class.java)
                if (course != null) {
                    classmatesList.clear()
                    for (userId in course.members) {
                        fetchUserDetails(userId)
                    }
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(requireContext(), "Failed to load classmates", Toast.LENGTH_SHORT).show()
                Log.e("CourseClassmatesFragment", "Error loading classmates: ${error.message}")
            }
        })
    }

    private fun fetchUserDetails(userId: String) {
        val userRef = database.child("users").child(userId)

        userRef.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val user = snapshot.getValue(User::class.java)
                if (user != null) {
                    classmatesList.add(user)
                    adapter.notifyDataSetChanged()
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e("CourseClassmatesFragment", "Error loading user details: ${error.message}")
            }
        })
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
