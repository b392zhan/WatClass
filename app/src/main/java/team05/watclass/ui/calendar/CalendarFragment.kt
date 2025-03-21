package team05.watclass.ui.calendar

import android.app.AlertDialog
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.alamkanak.weekview.WeekView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import team05.watclass.R
import team05.watclass.databinding.FragmentCalendarBinding
import team05.watclass.ui.calendar.adapter.MyCustomSimpleAdapter
import team05.watclass.ui.calendar.adapter.MyEvent
import java.util.Calendar
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import team05.watclass.model.CourseEvent
import java.text.SimpleDateFormat
import java.util.Locale
import team05.watclass.network.CourseApiClient
import java.util.TimeZone

class CalendarFragment : Fragment() {

    private var _binding: FragmentCalendarBinding? = null
    private val binding get() = _binding!!

    private lateinit var databaseReference: DatabaseReference
    private lateinit var adapter: MyCustomSimpleAdapter
    private val events = mutableListOf<MyEvent>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCalendarBinding.inflate(inflater, container, false)

        setupWeekView()
        setupNavigationButtons()
        observeFirebaseEvents()
        setupFabButton() // Add FAB button functionality


        val refreshNeeded = arguments?.getBoolean("refresh_calendar", false) ?: false
        if (refreshNeeded) {
            binding.weekView.invalidate() // refresh UI
        }

        return binding.root
    }

    private fun fetchUserCourses() {
        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val coursesRef = FirebaseDatabase.getInstance().getReference("courses")

        coursesRef.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val enrolledCourses = mutableListOf<String>()
                val apiCourses = mutableListOf<Pair<String, String>>() // API Course List

                for (courseSnapshot in snapshot.children) {
                    val courseId = courseSnapshot.key ?: continue
                    val courseIdentifier = courseSnapshot.child("courseId").getValue(String::class.java) ?: continue
                    val members = courseSnapshot.child("members").children.mapNotNull { it.getValue(String::class.java) }

                    if (members.contains(userId)) {
                        enrolledCourses.add(courseId)

                        // Extract API subject and catalogNumber
                        val parts = courseIdentifier.split(" ")
                        if (parts.size >= 2 && parts[1].length == 3) {
                            val subject = parts[0]
                            val catalogNumber = parts[1]
                            apiCourses.add(Pair(subject, catalogNumber))
                        }
                    }
                }

                if (enrolledCourses.isNotEmpty()) {
                    fetchCourseEvents(enrolledCourses) // Fetch Firebase course events
                }

                if (apiCourses.isNotEmpty()) {
                    fetchCourseSchedules(apiCourses) // Fetch course lectures from API
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(requireContext(), "Database error: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun fetchCourseEvents(courseIds: List<String>) {
        val database = FirebaseDatabase.getInstance().getReference("courseEvents")

        for (courseId in courseIds) {
            database.orderByChild("courseId").equalTo(courseId)
                .addListenerForSingleValueEvent(object : ValueEventListener {
                    override fun onDataChange(snapshot: DataSnapshot) {
                        if (!snapshot.exists()) {
                            Log.w("CalendarFragment", "No course events found for courseId: $courseId")
                            return
                        }

                        for (childSnapshot in snapshot.children) {
                            try {
                                val courseEvent = childSnapshot.getValue(CourseEvent::class.java)
                                if (courseEvent != null) {
                                    // Convert CourseEvent → MyEvent for rendering
                                    val myEvent = MyEvent(
                                        id = courseEvent.id.hashCode().toLong(), // Ensure unique ID
                                        title = courseEvent.title,
                                        startTime = courseEvent.startTime,
                                        endTime = courseEvent.endTime,
                                        note = courseEvent.note,
                                        type = courseEvent.type
                                    )

                                    Log.d("CalendarFragment", "Loaded course event: ${myEvent.title}")
                                    events.add(myEvent) // Add to events list
                                } else {
                                    Log.e("CalendarFragment", "Error: CourseEvent is null!")
                                }
                            } catch (e: Exception) {
                                Log.e("CalendarFragment", "Exception parsing CourseEvent: ${e.message}")
                            }
                        }
                        adapter.submitList(events) // Refresh UI after adding events
                    }

                    override fun onCancelled(error: DatabaseError) {
                        Log.e("CalendarFragment", "Firebase error: ${error.message}")
                    }
                })
        }
    }




    private fun fetchCourseSchedules(courses: List<Pair<String, String>>) {
        lifecycleScope.launch(Dispatchers.IO) {
            val termCode = "1251"

            for ((subject, catalogNumber) in courses) {
                val jsonResponse = CourseApiClient.fetchCourseSchedule(termCode, subject, catalogNumber)
                if (jsonResponse != null) {
                    val courseEvents = parseCourseSchedule(jsonResponse, subject, catalogNumber)
                    withContext(Dispatchers.Main) {
                        events.addAll(courseEvents)
                        adapter.submitList(events)
                    }
                } else {
                    Log.e("API_ERROR", "Failed to fetch course: $subject $catalogNumber")
                }
            }
        }
    }


    private fun parseCourseSchedule(jsonArray: JSONArray,subject: String, catalogNumber: String): List<MyEvent> {
        val eventsList = mutableListOf<MyEvent>()
        var tut_section = 0
        var lab_section = 0

        for (i in 0 until jsonArray.length()) {
            val course = jsonArray.getJSONObject(i)
            if(course.has("courseComponent") && course.getString("courseComponent") == "TUT"){
                if(tut_section == 0){
                    tut_section = course.getInt("classSection")
                }
            }

            if(course.has("courseComponent") && course.getString("courseComponent") == "LAB"){
                if(lab_section == 0){
                    lab_section = course.getInt("classSection")
                }
            }

            if (!course.has("classSection")){
                continue
            }else if (course.getInt("classSection") != 1 && course.getInt("classSection") != tut_section
                && course.getInt("classSection") != lab_section){
                continue

            }

            val courseTitle = "$subject $catalogNumber ${course.getString("courseComponent")}"
            val scheduleArray = course.getJSONArray("scheduleData")

            for (j in 0 until scheduleArray.length()) {
                val schedule = scheduleArray.getJSONObject(j)

                val startDate = schedule.getString("scheduleStartDate").substring(0, 10)
                val endDate = schedule.getString("scheduleEndDate").substring(0, 10)
                val startTime = schedule.getString("classMeetingStartTime").substring(11, 16)
                val endTime = schedule.getString("classMeetingEndTime").substring(11, 16)
                val days = schedule.getString("classMeetingDayPatternCode")

                val eventStartMillisList = convertToMillisList(startDate, endDate, days, startTime)
                val eventEndMillisList = convertToMillisList(startDate, endDate, days, endTime)

                for (k in eventStartMillisList.indices) {
                    val event = MyEvent(
                        id = (courseTitle + startTime + days).hashCode().toLong(),
                        title = courseTitle,
                        type = "class",
                        startTime = eventStartMillisList[k],
                        endTime = eventEndMillisList[k],
                        note = "From API"
                    )
                    eventsList.add(event)
                }
            }
        }
        return eventsList
    }

    private fun convertToMillisList(startDate: String, endDate: String, days: String, time: String): List<Long> {
        val localTimeZone = TimeZone.getDefault() // 使用设备的本地时区
        val sdfDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).apply { timeZone = localTimeZone }
        val sdfTime = SimpleDateFormat("HH:mm", Locale.getDefault()).apply { timeZone = localTimeZone }
        val calendar = Calendar.getInstance(localTimeZone)

        val startDateMillis = sdfDate.parse(startDate)?.time ?: return emptyList()
        val endDateMillis = sdfDate.parse(endDate)?.time ?: return emptyList()

        val timeDate = sdfTime.parse(time) ?: return emptyList()
        val dayMapping = mapOf(
            'M' to Calendar.MONDAY,
            'T' to Calendar.TUESDAY,
            'W' to Calendar.WEDNESDAY,
            'R' to Calendar.THURSDAY,
            'F' to Calendar.FRIDAY
        )

        val millisList = mutableListOf<Long>()
        calendar.timeInMillis = startDateMillis

        while (calendar.timeInMillis <= endDateMillis) {
            if (days.contains(dayMapping.entries.find { it.value == calendar.get(Calendar.DAY_OF_WEEK) }?.key ?: ' ')) {
                val eventTime = Calendar.getInstance(localTimeZone)
                eventTime.timeInMillis = calendar.timeInMillis
                eventTime.set(Calendar.HOUR_OF_DAY, timeDate.hours)
                eventTime.set(Calendar.MINUTE, timeDate.minutes)
                eventTime.set(Calendar.SECOND, 0)
                millisList.add(eventTime.timeInMillis)
            }
            calendar.add(Calendar.DAY_OF_MONTH, 1)
        }
        return millisList
    }

    private fun setupFabButton() {
        binding.fabAddEvent.bringToFront()
        binding.fabAddEvent.setOnClickListener {
            findNavController().navigate(R.id.action_calendar_to_add_event)
        }
    }

    private fun setupWeekView() {
        val weekView: WeekView = binding.weekView
        adapter = MyCustomSimpleAdapter()
        weekView.adapter = adapter
        weekView.scrollToTime(9, 0)

        adapter.onEventClick = { event, _ ->
            Toast.makeText(requireContext(), "Clicked: ${event.title}", Toast.LENGTH_SHORT).show()
        }

        adapter.onEventLongClick = { event ->
            showDeleteConfirmationDialog(event)
        }
    }

    private fun setupNavigationButtons() {
        binding.prevWeekButton.setOnClickListener {
            binding.weekView.scrollToDate(binding.weekView.firstVisibleDate.apply {
                add(Calendar.DAY_OF_MONTH, -7)
            })
        }

        binding.nextWeekButton.setOnClickListener {
            binding.weekView.scrollToDate(binding.weekView.firstVisibleDate.apply {
                add(Calendar.DAY_OF_MONTH, 7)
            })
        }
    }

    private fun observeFirebaseEvents() {
        val userId = FirebaseAuth.getInstance().currentUser?.uid
        if (userId != null) {
            val userEventsRef = FirebaseDatabase.getInstance().getReference("events/$userId")

            // Fetch personal events first
            userEventsRef.addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    events.clear()
                    try {
                        binding.weekView.invalidate()
                    }catch (_: Exception){}
                    for (childSnapshot in snapshot.children) {
                        val event = childSnapshot.getValue(MyEvent::class.java)
                        if (event != null) {
                            events.add(event)
                        }
                    }

                    // Fetch user's enrolled courses and course events
                    fetchUserCourses()
                }

                override fun onCancelled(error: DatabaseError) {
                    Log.e("CalendarFragment", "Error loading personal events: ${error.message}")
                }
            })
        } else {
            Log.e("CalendarFragment", "User is null, cannot fetch events")
        }
    }



    private fun showDeleteConfirmationDialog(event: MyEvent) {
        AlertDialog.Builder(requireContext())
            .setTitle("Delete Event")
            .setMessage("Are you sure you want to delete this event?")
            .setPositiveButton("Delete") { _, _ ->
                deleteEventFromFirebase(event)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun deleteEventFromFirebase(event: MyEvent) {
        val userId = FirebaseAuth.getInstance().currentUser?.uid
        if (userId != null) {
            val userEventsRef = FirebaseDatabase.getInstance().getReference("events/$userId")

            userEventsRef.orderByChild("id").equalTo(event.id.toDouble()).get()
                .addOnSuccessListener { snapshot ->
                    for (child in snapshot.children) {
                        child.ref.removeValue().addOnSuccessListener {
                            Toast.makeText(requireContext(), "Event deleted", Toast.LENGTH_SHORT).show()
                        }.addOnFailureListener {
                            Toast.makeText(requireContext(), "Failed to delete event", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
                .addOnFailureListener {
                    Toast.makeText(requireContext(), "Error deleting event", Toast.LENGTH_SHORT).show()
                }
        }
    }

    override fun onStop() {
        super.onStop()
    }


    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
