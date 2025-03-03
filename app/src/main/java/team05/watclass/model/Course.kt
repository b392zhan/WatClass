package team05.watclass.model

data class Course(
    val id: String = "",          // Unique course ID (Firebase key)
    val courseId: String = "",     // Course identifier (e.g., "CS 446 - 001")
    val courseCode: String = "",   // Course code (e.g., "6345")
    val courseName: String = "",   // Full course name (e.g., "Software Design")
    val startDate: String = "",    // Course start date (YYYY-MM-DD)
    val endDate: String = "",      // Course end date (YYYY-MM-DD)
    val members: List<String> = emptyList()  // List of enrolled member user IDs
) {
    fun toMap(): Map<String, Any> {
        return mapOf(
            "id" to id,
            "courseId" to courseId,
            "courseCode" to courseCode,
            "courseName" to courseName,
            "startDate" to startDate,
            "endDate" to endDate,
            "members" to members
        )
    }
}
