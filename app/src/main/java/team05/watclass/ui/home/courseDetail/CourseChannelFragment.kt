package team05.watclass.ui.home.courseDetail

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import team05.watclass.databinding.FragmentCourseChannelBinding
import team05.watclass.model.Posting
import team05.watclass.ui.home.PostingListAdapter
import team05.watclass.viewmodel.CourseViewModel
import com.google.firebase.auth.FirebaseAuth

class CourseChannelFragment : Fragment() {

    private var _binding: FragmentCourseChannelBinding? = null
    private val binding get() = _binding!!

    private val courseViewModel: CourseViewModel by viewModels()
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()

    private lateinit var postingAdapter: PostingListAdapter
    private var courseId: String? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentCourseChannelBinding.inflate(inflater, container, false)

        // Retrieve the courseId from fragment arguments
        courseId = arguments?.getString("courseId")

        setupRecyclerView()
        observePostings()
        setupSendButton()

        // Load postings for the course if courseId is not null
        courseId?.let { cid ->
            courseViewModel.loadPostingsForCourse(cid)
        }

        return binding.root
    }

    private fun setupRecyclerView() {
        postingAdapter = PostingListAdapter()
        binding.recyclerChannelPosts.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerChannelPosts.adapter = postingAdapter
    }

    private fun observePostings() {
        courseViewModel.postings.observe(viewLifecycleOwner) { postings ->
            postingAdapter.submitList(postings)
            // Optionally scroll to bottom
            binding.recyclerChannelPosts.scrollToPosition(postings.size - 1)
        }
    }

    private fun setupSendButton() {
        binding.buttonSend.setOnClickListener {
            val messageText = binding.editTextMessage.text.toString().trim()
            if (messageText.isEmpty()) {
                Toast.makeText(requireContext(), "Cannot send empty message", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val currentUserId = auth.currentUser?.uid ?: ""
            if (currentUserId.isEmpty()) {
                Toast.makeText(requireContext(), "User not authenticated", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val newPosting = Posting(
                id = "",              // Will be assigned by Firebase
                courseId = courseId ?: "",
                authorId = currentUserId,
                content = messageText,
                timestamp = System.currentTimeMillis()
            )

            courseId?.let { cid ->
                courseViewModel.addPosting(cid, newPosting).observe(viewLifecycleOwner) { result ->
                    if (result.isSuccess) {
                        binding.editTextMessage.setText("") // Clear input
                    } else {
                        Toast.makeText(requireContext(), "Failed to send message", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
