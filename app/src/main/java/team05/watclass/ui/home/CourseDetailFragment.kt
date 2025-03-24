package team05.watclass.ui.home

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.google.android.material.tabs.TabLayoutMediator
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import team05.watclass.R
import team05.watclass.databinding.FragmentCourseDetailBinding
import team05.watclass.ui.home.courseDetail.CourseDetailPagerAdapter

class CourseDetailFragment : Fragment() {

    private var _binding: FragmentCourseDetailBinding? = null
    private val binding get() = _binding!!
    private val courseViewModel: CourseViewModel by viewModels()
    private var courseId: String? = null
    private lateinit var database: DatabaseReference
    private val userId = FirebaseAuth.getInstance().currentUser?.uid

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCourseDetailBinding.inflate(inflater, container, false)
        database = FirebaseDatabase.getInstance().reference

        // Retrieve courseId from arguments
        courseId = arguments?.getString("courseId")
        Log.d("CourseDetailFragment", "Received courseId: $courseId")

        // Set up ViewPager for course sections
        val pagerAdapter = CourseDetailPagerAdapter(this, courseId)
        binding.viewPager.adapter = pagerAdapter

        // Link TabLayout with ViewPager2
        TabLayoutMediator(binding.tabLayout, binding.viewPager) { tab, position ->
            tab.text = when (position) {
                0 -> "Home"
                1 -> "Channel"
                2 -> "Classmates"
                else -> throw IllegalStateException("Unexpected position $position")
            }
        }.attach()

        // Handle Exit Course button
        binding.btnExitCourse.setOnClickListener {
            exitCourse()
        }

        return binding.root
    }

    private fun exitCourse() {
        if (userId == null || courseId == null) {
            Toast.makeText(requireContext(), "Error: Invalid user or course", Toast.LENGTH_SHORT).show()
            return
        }

        val courseRef = database.child("courses").child(courseId!!)
        val membersRef = courseRef.child("members")

        membersRef.get().addOnSuccessListener { snapshot ->
            val membersList = snapshot.children.mapNotNull { it.getValue(String::class.java) }.toMutableList()

            if (userId !in membersList) {
                Toast.makeText(requireContext(), "You are not in this course", Toast.LENGTH_SHORT).show()
                return@addOnSuccessListener
            }

            // Remove user from the list
            membersList.remove(userId)

            membersRef.setValue(membersList).addOnSuccessListener {
                Toast.makeText(requireContext(), "Successfully exited course", Toast.LENGTH_SHORT).show()

                // Navigate FIRST, before doing more DB operations
                findNavController().navigate(R.id.navigation_home)

                // Then check for course deletion in background
                checkAndDeleteCourseIfNoInstructorsLeft()
            }.addOnFailureListener {
                Toast.makeText(requireContext(), "Failed to exit course", Toast.LENGTH_SHORT).show()
            }
        }.addOnFailureListener {
            Toast.makeText(requireContext(), "Error retrieving course members", Toast.LENGTH_SHORT).show()
        }
    }


    private fun checkAndDeleteCourseIfNoInstructorsLeft() {
        val membersRef = database.child("courses").child(courseId!!).child("members")

        membersRef.get().addOnSuccessListener { snapshot ->
            val membersList = snapshot.children.mapNotNull { it.getValue(String::class.java) }

            // 🔍 Check if any instructor remains in the course
            var hasInstructor = false
            val userRef = database.child("users")

            var processedCount = 0
            if (membersList.isEmpty()) {
                // If no members remain, delete the course immediately
                deleteCourse()
                return@addOnSuccessListener
            }

            for (memberId in membersList) {
                userRef.child(memberId).child("userType").get().addOnSuccessListener { userSnapshot ->
                    if (userSnapshot.getValue(String::class.java) == "instructor") {
                        hasInstructor = true
                    }

                    processedCount++
                    if (processedCount == membersList.size && !hasInstructor) {
                        // No instructors left, delete the course
                        deleteCourse()
                    }
                }
            }
        }
    }

    private fun deleteCourse() {
        val id = courseId
        if (id == null) {
            Log.e("CourseDetailFragment", "Course ID is null, can't delete course.")
            return
        }

        database.child("courses").child(id).removeValue().addOnSuccessListener {
            if (isAdded) {
                Toast.makeText(requireContext(), "Course deleted as no instructors remained", Toast.LENGTH_SHORT).show()
            }
        }.addOnFailureListener {
            if (isAdded) {
                Toast.makeText(requireContext(), "Failed to delete course", Toast.LENGTH_SHORT).show()
            }
        }
    }



    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
