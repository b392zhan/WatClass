package team05.watclass.ui.home.courseDetail

import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter

class CourseDetailPagerAdapter(fragment: Fragment) : FragmentStateAdapter(fragment) {

    override fun getItemCount(): Int = 3  // Three tabs

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> CourseHomeFragment()  // Home tab
            1 -> CourseChannelFragment()  // Channel tab
            2 -> CourseClassmatesFragment()  // Classmates tab
            else -> throw IllegalStateException("Invalid position $position")
        }
    }
}