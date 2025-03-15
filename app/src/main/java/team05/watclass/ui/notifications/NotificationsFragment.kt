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


        database.child(userId).addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                notificationList.clear()

                val androidTimeZone = TimeZone.getDefault() // ✅ 获取虚拟机的时区
                val currentTime = Calendar.getInstance(androidTimeZone).timeInMillis
                val futureTime = currentTime + (15 * 60 * 1000)

                for (eventSnapshot in snapshot.children) {
                    val startTime = eventSnapshot.child("startTime").getValue(Long::class.java) ?: continue
                    val title = eventSnapshot.child("title").getValue(String::class.java) ?: "Unknown"
                    val note = eventSnapshot.child("note").getValue(String::class.java) ?: ""


                    if (startTime in currentTime..(futureTime)) {
                        notificationList.add(NotificationItem(title, startTime))
                    }
                }


                adapter.notifyDataSetChanged()
                notificationViewModel.updateNotificationCount(notificationList.size)
            }

            override fun onCancelled(error: DatabaseError) {

            }
        })
    }


    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
