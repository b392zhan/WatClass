package team05.watclass.ui.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import team05.watclass.MainActivity
import team05.watclass.R
import team05.watclass.model.CourseEvent
import java.util.*

class NotificationViewModel(private val context: Context) : ViewModel() {

    private val _notificationCount = MutableLiveData(0)
    val notificationCount: LiveData<Int> get() = _notificationCount

    private val handler = Handler(Looper.getMainLooper())
    private val refreshInterval = 10 * 1000L
    private val database = FirebaseDatabase.getInstance().getReference("events")

    private val CHANNEL_ID = "event_notifications"
    private val NOTIFICATION_ID = 1001

    init {
        createNotificationChannel()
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

        // Check personal events (MyEvent)
        personalEventsRef.get().addOnSuccessListener { snapshot ->
            for (eventSnapshot in snapshot.children) {
                val startTime = eventSnapshot.child("startTime").getValue(Long::class.java) ?: continue
                if (startTime in currentTime..futureTime) {
                    count++
                }
            }

            checkCourseEvents(userId, count)
        }
    }

    // Check enrolled course events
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

    // Fetch course event notifications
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

            Log.d("NotificationViewModel", "Total upcoming notifications: $count")
            updateNotificationCount(count)
        }
    }

    fun updateNotificationCount(count: Int) {
        _notificationCount.postValue(count)

        // **显示或移除 Android 通知**
        if (count > 0) {
            showPersistentNotification()
        } else {
            removeNotification()
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "Event Notifications"
            val descriptionText = "Notifies about upcoming events"
            val importance = NotificationManager.IMPORTANCE_LOW
            val channel = NotificationChannel(CHANNEL_ID, name, importance).apply {
                description = descriptionText
            }
            val notificationManager: NotificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun showPersistentNotification() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            Log.w("NotificationViewModel", "Missing POST_NOTIFICATIONS permission, skipping notification.")
            return // **没有权限时，跳过通知**
        }

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("FROM_NOTIFICATION", true)
        }

        val pendingIntent = PendingIntent.getActivity(
            context, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.bell_badge)
            .setContentTitle("You have new events")
            .setContentText("You have upcoming events")
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()

        with(NotificationManagerCompat.from(context)) {
            notify(NOTIFICATION_ID, notification)
        }
    }

    // remove notification
    private fun removeNotification() {
        with(NotificationManagerCompat.from(context)) {
            cancel(NOTIFICATION_ID)
        }
    }

    override fun onCleared() {
        super.onCleared()
        handler.removeCallbacksAndMessages(null)
    }

    class Factory(private val context: Context) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(NotificationViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return NotificationViewModel(context) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}


