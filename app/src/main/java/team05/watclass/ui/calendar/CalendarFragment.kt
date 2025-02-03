package team05.watclass.ui.calendar

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.alamkanak.weekview.WeekView
import team05.watclass.databinding.FragmentCalendarBinding
import team05.watclass.ui.calendar.adapter.MyCustomPagingAdapter
import team05.watclass.ui.calendar.adapter.MyCustomSimpleAdapter
import team05.watclass.ui.calendar.adapter.MyEvent
import java.util.Calendar
import team05.watclass.ui.calendar.adapter.LoadMoreHandler

class CalendarFragment : Fragment(), LoadMoreHandler {

    private var _binding: FragmentCalendarBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: WeekView.Adapter<MyEvent>

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCalendarBinding.inflate(inflater, container, false)

        
        setupWeekView()

        
        setupNavigationButtons()

        return binding.root
    }

    private fun setupWeekView() {
        val weekView: WeekView = binding.weekView

        
        adapter = MyCustomSimpleAdapter()
        weekView.adapter = adapter

        weekView.scrollToTime(9,0)
        val sampleEvents = loadSampleEvents()
        (adapter as? MyCustomSimpleAdapter)?.submitList(sampleEvents)

        
        (adapter as? MyCustomSimpleAdapter)?.onEventClick = { event, _ ->
            Toast.makeText(requireContext(), "Clicked: ${event.title}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setupNavigationButtons() {
        binding.prevWeekButton.setOnClickListener {
            binding.weekView.scrollToDate(binding.weekView.firstVisibleDate.apply { add(Calendar.DAY_OF_MONTH, -7) })
        }

        binding.nextWeekButton.setOnClickListener {
            binding.weekView.scrollToDate(binding.weekView.firstVisibleDate.apply { add(Calendar.DAY_OF_MONTH, 7) })
        }
    }

    private fun loadSampleEvents(): List<MyEvent> {
        val events = mutableListOf<MyEvent>()
        val today = Calendar.getInstance()
        val tomorrow = (today.clone() as Calendar).apply {
            add(Calendar.DAY_OF_MONTH, 1)
        }

        val startTime1 = (today.clone() as Calendar).apply {
            set(Calendar.HOUR_OF_DAY, 10)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0) 
            set(Calendar.MILLISECOND, 0) 
        }
        val endTime1 = (startTime1.clone() as Calendar).apply {
            set(Calendar.HOUR_OF_DAY, 11)
        }
        events.add(MyEvent(1, "Test Event 1", startTime1, endTime1))

        
        val startTime2 = (tomorrow.clone() as Calendar).apply {
            set(Calendar.HOUR_OF_DAY, 14)
            set(Calendar.MINUTE, 0)
        }
        val endTime2 = (startTime2.clone() as Calendar).apply {
            set(Calendar.HOUR_OF_DAY, 16)
        }
        events.add(MyEvent(2, "Test Event 2", startTime2, endTime2))

        return events
    }

    override fun loadMore(startDate: Calendar, endDate: Calendar) {
        val newEvents = mutableListOf<MyEvent>()

        val startTime = Calendar.getInstance().apply {
            timeInMillis = startDate.timeInMillis
            set(Calendar.HOUR_OF_DAY, 9)
        }
        val endTime = (startTime.clone() as Calendar).apply {
            set(Calendar.HOUR_OF_DAY, 10)
        }
        newEvents.add(MyEvent(3, "Server-loaded Event", startTime, endTime))

        (adapter as? MyCustomPagingAdapter)?.submitList(newEvents)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}