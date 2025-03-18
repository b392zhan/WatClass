package team05.watclass.ui.home

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.google.android.material.tabs.TabLayoutMediator
import team05.watclass.databinding.FragmentCourseDetailBinding
import team05.watclass.ui.home.courseDetail.CourseDetailPagerAdapter

class CourseDetailFragment : Fragment() {

    private var _binding: FragmentCourseDetailBinding? = null
    private val binding get() = _binding!!
    private val courseViewModel: CourseViewModel by viewModels()
    private var courseId: String? = null  // Store courseId

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCourseDetailBinding.inflate(inflater, container, false)

        // Retrieve courseId from arguments
        courseId = arguments?.getString("courseId")
        Log.d("CourseDetailFragment", "Received courseId: $courseId") // debugging Log

        // Pass courseId to ViewPager Adapter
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

        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
