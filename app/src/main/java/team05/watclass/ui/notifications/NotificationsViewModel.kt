package team05.watclass.ui.notifications

import android.os.Handler
import android.os.Looper
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class NotificationViewModel : ViewModel() {

    private val _notificationCount = MutableLiveData(0)
    val notificationCount: LiveData<Int> get() = _notificationCount

    private val handler = Handler(Looper.getMainLooper())
    private val refreshInterval = 60 * 1000L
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

    private fun checkUpcomingEvents() {
        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return

        database.child(userId).get().addOnSuccessListener { snapshot ->
            val currentTime = System.currentTimeMillis() - (4 * 60 * 60 * 1000)
            val futureTime = currentTime + (15 * 60 * 1000)

            var count = 0
            for (eventSnapshot in snapshot.children) {
                val startTime = eventSnapshot.child("startTime").getValue(Long::class.java) ?: continue
                if (startTime in currentTime..futureTime) {
                    count++
                }
            }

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


