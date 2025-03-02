package team05.watclass.ui.home.repository

import team05.watclass.ui.home.models.Course
import team05.watclass.ui.home.models.Posting

interface CourseRepository {
    fun getCoursesForUser(userId: String): List<Course>
    fun getPostingsForCourse(courseId: String): List<Posting>
}
