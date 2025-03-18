package team05.watclass.ui.home.courseDetail

import android.os.Bundle
import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter

class CourseDetailPagerAdapter(fragment: Fragment, private val courseId: String?) : FragmentStateAdapter(fragment) {
    override fun getItemCount(): Int = 3  // Three tabs: Home, Channel, Classmates

    override fun createFragment(position: Int): Fragment {
        val fragment: Fragment = when (position) {
            0 -> CourseHomeFragment()
            1 -> CourseChannelFragment()
            2 -> CourseClassmatesFragment()
            else -> throw IllegalStateException("Unexpected position $position")
        }
        fragment.arguments = Bundle().apply {
            putString("courseId", courseId)  // Pass courseId to each fragment
        }
        return fragment
    }
}
