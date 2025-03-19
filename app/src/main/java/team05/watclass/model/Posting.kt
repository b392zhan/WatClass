package team05.watclass.model

data class Posting(
    val id: String = "",        // Unique posting ID (Firebase push key)
    val courseId: String = "",  // ID of the course this posting belongs to
    val authorId: String = "",  // User ID of the posting's author
    val content: String = "",   // The message text
    val timestamp: Long = 0     // Milliseconds since epoch for sorting/ display
)
