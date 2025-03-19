package team05.watclass.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.auth.FirebaseAuth
import androidx.navigation.fragment.findNavController
import team05.watclass.R
import com.google.firebase.database.*
import team05.watclass.databinding.FragmentHomeBinding
import team05.watclass.model.Course
import team05.watclass.viewmodel.CourseViewModel

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private lateinit var database: DatabaseReference
    private lateinit var courseAdapter: CourseListAdapter
    private val homeViewModel: HomeViewModel by viewModels()
    private val courseViewModel: CourseViewModel by viewModels()
    private val userId = FirebaseAuth.getInstance().currentUser?.uid

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        database = FirebaseDatabase.getInstance().reference

        // 🔹 Set button to GONE initially to prevent flashing
        binding.fabAddCourse.visibility = View.GONE

        setupRecyclerView()
        setupJoinCourseButton()
        loadUserCourses()
        checkUserType() // ✅ Only show button if instructor

        homeViewModel.userName.observe(viewLifecycleOwner) { name ->
            binding.profileName.text = name
        }

        // Navigate to Add Course Page
        binding.fabAddCourse.setOnClickListener {
            findNavController().navigate(R.id.action_home_to_add_class)
        }

        return binding.root
    }

    private fun checkUserType() {
        if (userId == null) return

        database.child("users").child(userId).child("userType").get()
            .addOnSuccessListener { snapshot ->
                val userType = snapshot.getValue(String::class.java) ?: "student"
                if (userType == "instructor") {
                    binding.fabAddCourse.visibility = View.VISIBLE // ✅ Show only for instructors
                }
            }
            .addOnFailureListener {
                binding.fabAddCourse.visibility = View.GONE // ✅ Hide in case of error
            }
    }

    private fun setupRecyclerView() {
        courseAdapter = CourseListAdapter { course ->
            val bundle = Bundle().apply {
                putString("courseId", course.id)
            }
            findNavController().navigate(R.id.navigation_courseDetail, bundle)
        }
        binding.recyclerCourses.layoutManager = LinearLayoutManager(context)
        binding.recyclerCourses.adapter = courseAdapter
    }

    private fun setupJoinCourseButton() {
        binding.btnJoinCourse.setOnClickListener {
            val courseCode = binding.inputCourseCode.text.toString().trim()
            if (courseCode.isEmpty()) {
                Toast.makeText(requireContext(), "Please enter a Course Code", Toast.LENGTH_SHORT).show()
            } else {
                joinCourseByCode(courseCode)
            }
        }
    }

    private fun joinCourseByCode(courseCode: String) {
        if (userId == null) {
            Toast.makeText(requireContext(), "User not authenticated", Toast.LENGTH_SHORT).show()
            return
        }

        val coursesRef = database.child("courses")

        coursesRef.orderByChild("courseCode").equalTo(courseCode)
            .get().addOnSuccessListener { snapshot ->
                if (!snapshot.exists()) {
                    Toast.makeText(requireContext(), "Course not found", Toast.LENGTH_SHORT).show()
                    return@addOnSuccessListener
                }

                for (courseSnapshot in snapshot.children) {
                    val courseId = courseSnapshot.key ?: continue
                    val membersRef = database.child("courses").child(courseId).child("members")

                    membersRef.get().addOnSuccessListener { membersSnapshot ->
                        val membersList = membersSnapshot.children.mapNotNull { it.getValue(String::class.java) }.toMutableList()

                        if (userId in membersList) {
                            Toast.makeText(requireContext(), "You are already in this course", Toast.LENGTH_SHORT).show()
                        } else {
                            membersList.add(userId)
                            membersRef.setValue(membersList).addOnSuccessListener {
                                Toast.makeText(requireContext(), "Successfully joined course!", Toast.LENGTH_SHORT).show()
                                binding.inputCourseCode.text.clear()
                                loadUserCourses()
                            }.addOnFailureListener {
                                Toast.makeText(requireContext(), "Failed to join course", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                    break
                }
            }.addOnFailureListener {
                Toast.makeText(requireContext(), "Error finding course", Toast.LENGTH_SHORT).show()
            }
    }

    private fun loadUserCourses() {
        if (userId == null) return

        courseViewModel.loadUserCourses()
        courseViewModel.courses.observe(viewLifecycleOwner) { userCourses ->
            courseAdapter.submitList(userCourses)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
