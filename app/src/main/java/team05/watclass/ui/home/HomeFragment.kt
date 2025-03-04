package team05.watclass.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.navigation.fragment.findNavController
import team05.watclass.R
import team05.watclass.databinding.FragmentHomeBinding
import team05.watclass.viewmodel.CourseViewModel

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    // ViewModels
    private val homeViewModel: HomeViewModel by viewModels()  // Loads user data
    private val courseViewModel: CourseViewModel by viewModels()  // Loads courses from Firebase

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)

        // Update profile name from HomeViewModel
        homeViewModel.userName.observe(viewLifecycleOwner) { name ->
            binding.profileName.text = name
        }

        // Set up RecyclerView for courses
        val courseAdapter = CourseListAdapter { course ->
            val bundle = Bundle().apply {
                putString("courseId", course.id)
            }
            findNavController().navigate(R.id.navigation_courseDetail, bundle)
        }
        binding.recyclerCourses.layoutManager = LinearLayoutManager(context)
        binding.recyclerCourses.adapter = courseAdapter

        // Load user courses
        courseViewModel.loadUserCourses()
        courseViewModel.courses.observe(viewLifecycleOwner) { userCourses ->
            courseAdapter.submitList(userCourses)
        }

        // Navigate to Add Course Page
        binding.fabAddCourse.setOnClickListener {
            findNavController().navigate(R.id.action_home_to_add_class)
        }

        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
