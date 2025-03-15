package team05.watclass.ui.notifications

import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import team05.watclass.R
import java.util.Calendar
import java.util.TimeZone
import java.util.concurrent.TimeUnit

data class NotificationItem(val title: String, val startTime: Long)

class NotificationsAdapter(private val notifications: List<NotificationItem>) :
    RecyclerView.Adapter<NotificationsAdapter.NotificationViewHolder>() {

    private val handler = Handler(Looper.getMainLooper())
    private val updateInterval = 60 * 1000L

    inner class NotificationViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val title: TextView = itemView.findViewById(R.id.course_title)
        val dueTime: TextView = itemView.findViewById(R.id.course_end_date)

        fun bind(notification: NotificationItem) {
            title.text = notification.title
            updateDueTime(notification.startTime)
            startUpdatingTime(notification.startTime) //refresh every 1min
        }

        private fun updateDueTime(startTime: Long) {
            val androidTimeZone = TimeZone.getDefault() // ✅ 获取虚拟机的时区
            val currentTime = Calendar.getInstance(androidTimeZone).timeInMillis
            val timeDiff = startTime - currentTime
            val minutesRemaining = TimeUnit.MILLISECONDS.toMinutes(timeDiff)

            dueTime.text = when {
                minutesRemaining > 0 -> "Start in $minutesRemaining minutes"
                else -> "Event Started!"
            }
        }

        private fun startUpdatingTime(startTime: Long) {
            val runnable = object : Runnable {
                override fun run() {
                    updateDueTime(startTime)
                    handler.postDelayed(this, updateInterval) // refresh
                }
            }
            handler.postDelayed(runnable, updateInterval)
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NotificationViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.notification_item, parent, false)
        return NotificationViewHolder(view)
    }

    override fun onBindViewHolder(holder: NotificationViewHolder, position: Int) {
        holder.bind(notifications[position])
    }

    override fun getItemCount(): Int = notifications.size
}
