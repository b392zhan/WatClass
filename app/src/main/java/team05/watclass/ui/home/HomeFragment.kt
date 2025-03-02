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

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    // Existing HomeViewModel for user data (unchanged)
    private val homeViewModel: HomeViewModel by viewModels()
    // New CourseViewModel to load dummy courses
    private val courseViewModel: CourseViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)

        // Update profile name from HomeViewModel
        homeViewModel.userName.observe(viewLifecycleOwner) { name ->
            binding.profileName.text = name
        }

        // Set up RecyclerView for courses
        val courseAdapter = CourseListAdapter { course ->
            // Navigate to Course Detail (here we simply pass the courseId via Bundle)
            val bundle = Bundle().apply {
                putString("courseId", course.id)
            }
            findNavController().navigate(R.id.navigation_courseDetail, bundle)
        }
        binding.recyclerCourses.layoutManager = LinearLayoutManager(context)
        binding.recyclerCourses.adapter = courseAdapter

        // Load dummy courses (using a dummy user id)
        courseViewModel.loadCourses("dummyUser")
        courseViewModel.courses.observe(viewLifecycleOwner) { courses ->
            courseAdapter.submitList(courses)
        }

        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
