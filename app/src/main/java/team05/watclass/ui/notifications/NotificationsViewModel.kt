package team05.watclass.ui.notifications

import android.os.Handler
import android.os.Looper
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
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
        val eventsRef = database.child(userId)
        val coursesRef = FirebaseDatabase.getInstance().getReference("courses")
        val courseEventsRef = FirebaseDatabase.getInstance().getReference("courseEvents")
        val androidTimeZone = TimeZone.getDefault()
        val currentTime = Calendar.getInstance(androidTimeZone).timeInMillis
        val futureTime = currentTime + (15 * 60 * 1000)

        var count = 0

        eventsRef.get().addOnSuccessListener { snapshot ->
            for (eventSnapshot in snapshot.children) {
                val startTime = eventSnapshot.child("startTime").getValue(Long::class.java) ?: continue
                if (startTime in currentTime..futureTime) {
                    count++
                }
            }

            courseEventsRef.get().addOnSuccessListener { courseEventsSnapshot ->
                coursesRef.get().addOnSuccessListener { coursesSnapshot ->
                    for (eventSnapshot in courseEventsSnapshot.children) {
                        val courseId = eventSnapshot.child("courseId").getValue(String::class.java) ?: continue
                        val startTime = eventSnapshot.child("startTime").getValue(Long::class.java) ?: continue

                        val members = coursesSnapshot.child("$courseId/members").children.mapNotNull {
                            it.getValue(String::class.java)
                        }

                        if (userId in members && startTime in currentTime..futureTime) {
                            count++
                        }
                    }

                    updateNotificationCount(count)
                }
            }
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


