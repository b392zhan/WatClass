package team05.watclass.ui.home.repository

import team05.watclass.ui.home.models.Course
import team05.watclass.ui.home.models.Posting

class DummyCourseRepository : CourseRepository {
    override fun getCoursesForUser(userId: String): List<Course> {
        return listOf(
            Course("1", "Mathematics", "Algebra, Calculus, and more"),
            Course("2", "History", "World History overview"),
            Course("3", "Science", "Physics and Chemistry")
        )
    }

    override fun getPostingsForCourse(courseId: String): List<Posting> {
        return listOf(
            Posting("1", "Welcome to the course!", "Instructor"),
            Posting("2", "Can anyone help with assignment 1?", "StudentA"),
            Posting("3", "Here is a useful resource.", "StudentB")
        )
    }
}
