package team05.watclass.model

data class CourseEvent(
    val id: String = "",
    val title: String = "",
    val note: String = "",
    val startTime: Long = 0L,
    val endTime: Long = 0L,
    val type: String = "",
    val courseId: String = ""  // Reference to which course this event belongs to
) {
    fun toMap(): Map<String, Any> {
        return mapOf(
            "id" to id,
            "title" to title,
            "note" to note,
            "startTime" to startTime,
            "endTime" to endTime,
            "type" to type,
            "courseId" to courseId
        )
    }
}
