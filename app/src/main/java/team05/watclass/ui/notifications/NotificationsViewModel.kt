package team05.watclass.ui.notifications

import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import team05.watclass.model.CourseEvent
import java.util.Calendar
import java.util.TimeZone

class NotificationViewModel : ViewModel() {

    private val _notificationCount = MutableLiveData(0)
    val notificationCount: LiveData<Int> get() = _notificationCount

    private val handler = Handler(Looper.getMainLooper())
    private val refreshInterval = 30 * 1000L
    private val database = FirebaseDatabase.getInstance().getReference("events")

    init {
        startPeriodicCheck()
    }

    private fun startPeriodicCheck() {
        val runnable = object : Runnable {
            override fun run() {
                checkUpcomingEvents()
                handler.postDelayed(this, refreshInterval)
            }
        }
        handler.postDelayed(runnable, refreshInterval)
    }

    fun checkUpcomingEvents() {
        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val androidTimeZone = TimeZone.getDefault()
        val currentTime = Calendar.getInstance(androidTimeZone).timeInMillis
        val futureTime = currentTime + (15 * 60 * 1000)
        var count = 0

        Log.d("NotificationViewModel", "Checking upcoming events for notifications...")

        val personalEventsRef = FirebaseDatabase.getInstance().getReference("events").child(userId)

        // 🔹 Check personal events (MyEvent)
        personalEventsRef.get().addOnSuccessListener { snapshot ->
            for (eventSnapshot in snapshot.children) {
                val startTime = eventSnapshot.child("startTime").getValue(Long::class.java) ?: continue
                if (startTime in currentTime..futureTime) {
                    count++
                }
            }

            // 🔥 Check course events after MyEvent
            checkCourseEvents(userId, count)
        }
    }


    // 🔹 Check enrolled course events
    private fun checkCourseEvents(userId: String, currentCount: Int) {
        val coursesRef = FirebaseDatabase.getInstance().getReference("courses")

        coursesRef.get().addOnSuccessListener { courseSnapshot ->
            val enrolledCourses = mutableListOf<String>()

            for (course in courseSnapshot.children) {
                val members = course.child("members").children.mapNotNull { it.getValue(String::class.java) }
                if (members.contains(userId)) {  // If user is in the course
                    enrolledCourses.add(course.key ?: "")
                }
            }

            Log.d("NotificationViewModel", "User is in courses: $enrolledCourses")

            if (enrolledCourses.isNotEmpty()) {
                fetchCourseEventNotifications(enrolledCourses, currentCount)
            } else {
                updateNotificationCount(currentCount)
            }
        }
    }

    // 🔹 Fetch course event notifications
    private fun fetchCourseEventNotifications(courseIds: List<String>, currentCount: Int) {
        val courseEventsRef = FirebaseDatabase.getInstance().getReference("courseEvents")
        val androidTimeZone = TimeZone.getDefault()
        val currentTime = Calendar.getInstance(androidTimeZone).timeInMillis
        val futureTime = currentTime + (15 * 60 * 1000)
        var count = currentCount

        courseEventsRef.get().addOnSuccessListener { snapshot ->
            for (eventSnapshot in snapshot.children) {
                val event = eventSnapshot.getValue(CourseEvent::class.java) ?: continue

                if (event.courseId in courseIds && event.startTime in currentTime..futureTime) {
                    count++
                }
            }

            Log.d("NotificationViewModel", "✅ Total upcoming notifications: $count")
            updateNotificationCount(count)
        }
    }




    fun updateNotificationCount(count: Int) {
        _notificationCount.postValue(count)
    }

    override fun onCleared() {
        super.onCleared()
        handler.removeCallbacksAndMessages(null)
    }
}


