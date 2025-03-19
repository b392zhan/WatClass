package team05.watclass.ui.notifications

import team05.watclass.R
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.view.MenuProvider
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import team05.watclass.databinding.FragmentNotificationsBinding
import team05.watclass.model.CourseEvent
import java.util.*
import kotlin.collections.ArrayList

class NotificationsFragment : Fragment() {

    private var _binding: FragmentNotificationsBinding? = null
    private val binding get() = _binding!!
    private lateinit var database: DatabaseReference
    private val notificationList = ArrayList<NotificationItem>()
    private lateinit var adapter: NotificationsAdapter
    private lateinit var notificationViewModel: NotificationViewModel // ViewModel

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentNotificationsBinding.inflate(inflater, container, false)

        notificationViewModel = ViewModelProvider(requireActivity()).get(NotificationViewModel::class.java)

        // init RecyclerView
        binding.recyclerView.layoutManager = LinearLayoutManager(context)
        adapter = NotificationsAdapter(notificationList)
        binding.recyclerView.adapter = adapter

        // connect Firebase
        database = FirebaseDatabase.getInstance().getReference("events")

        fetchNotifications()

        return binding.root
    }

    private fun fetchNotifications() {
        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return

        notificationList.clear()  // ✅ Clear list once at the start
        val androidTimeZone = TimeZone.getDefault()
        val currentTime = Calendar.getInstance(androidTimeZone).timeInMillis
        val futureTime = currentTime + (15 * 60 * 1000) // Next 15 minutes

        Log.d("NotificationsFragment", "Fetching notifications for user: $userId")

        val personalEventsRef = FirebaseDatabase.getInstance().getReference("events").child(userId)

        // 🔹 Fetch personal events (MyEvent) from `events/{userId}`
        personalEventsRef.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val personalEvents = mutableListOf<NotificationItem>()

                for (eventSnapshot in snapshot.children) {
                    val startTime = eventSnapshot.child("startTime").getValue(Long::class.java) ?: continue
                    val title = eventSnapshot.child("title").getValue(String::class.java) ?: "Unknown"

                    if (startTime in currentTime..futureTime) {
                        personalEvents.add(NotificationItem(title, startTime))
                    }
                }

                notificationList.addAll(personalEvents)  // ✅ Append MyEvent notifications
                Log.d("NotificationsFragment", "✅ MyEvent notifications: ${personalEvents.size}")

                fetchCourseEvents(userId)  // 🔥 Fetch course events after personal events
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e("NotificationsFragment", "❌ Error loading MyEvent: ${error.message}")
            }
        })
    }



    // 🔹 Fetch Course Events from `courseEvents`
    private fun fetchCourseEvents(userId: String) {
        val coursesRef = FirebaseDatabase.getInstance().getReference("courses")

        coursesRef.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val enrolledCourses = mutableListOf<String>()

                for (courseSnapshot in snapshot.children) {
                    val courseId = courseSnapshot.key ?: continue
                    val members = courseSnapshot.child("members").children.mapNotNull { it.getValue(String::class.java) }

                    if (members.contains(userId)) {  // user is in this course
                        enrolledCourses.add(courseId)
                    }
                }

                Log.d("NotificationsFragment", "Enrolled courses: $enrolledCourses")

                if (enrolledCourses.isNotEmpty()) {
                    fetchCourseEventDetails(enrolledCourses)
                } else {
                    updateNotificationsUI()
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e("NotificationsFragment", "❌ Error loading course memberships: ${error.message}")
            }
        })
    }

    // 🔹 Fetch course event details for enrolled courses
    private fun fetchCourseEventDetails(courseIds: List<String>) {
        val courseEventsRef = FirebaseDatabase.getInstance().getReference("courseEvents")
        val androidTimeZone = TimeZone.getDefault()
        val currentTime = Calendar.getInstance(androidTimeZone).timeInMillis
        val futureTime = currentTime + (15 * 60 * 1000)

        courseEventsRef.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val courseEvents = mutableListOf<NotificationItem>()

                for (eventSnapshot in snapshot.children) {
                    val event = eventSnapshot.getValue(CourseEvent::class.java) ?: continue

                    if (event.courseId in courseIds && event.startTime in currentTime..futureTime) {
                        courseEvents.add(NotificationItem(event.title, event.startTime))
                    }
                }

                notificationList.addAll(courseEvents)  // ✅ Append CourseEvent notifications
                Log.d("NotificationsFragment", "✅ CourseEvent notifications: ${courseEvents.size}")

                updateNotificationsUI()  // ✅ Update UI after fetching all event types
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e("NotificationsFragment", "❌ Error loading CourseEvent: ${error.message}")
            }
        })
    }



    // 🔹 Update UI and notification count
    private fun updateNotificationsUI() {
        adapter.notifyDataSetChanged()
        notificationViewModel.updateNotificationCount(notificationList.size)
        Log.d("NotificationsFragment", "✅ Notifications updated: ${notificationList.size}")
    }





    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
