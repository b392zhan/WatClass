package team05.watclass.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import team05.watclass.databinding.FragmentCourseDetailBinding

class CourseDetailFragment : Fragment() {

    private var _binding: FragmentCourseDetailBinding? = null
    private val binding get() = _binding!!
    private val courseViewModel: CourseViewModel by viewModels()
    private lateinit var postingAdapter: PostingListAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCourseDetailBinding.inflate(inflater, container, false)

        postingAdapter = PostingListAdapter()
        binding.recyclerViewPostings.layoutManager = LinearLayoutManager(context)
        binding.recyclerViewPostings.adapter = postingAdapter

        // Retrieve the courseId manually from the Bundle:
        val courseId = arguments?.getString("courseId") ?: ""
        courseViewModel.loadPostings(courseId)
        courseViewModel.postings.observe(viewLifecycleOwner) { postings ->
            postingAdapter.submitList(postings)
        }

        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
