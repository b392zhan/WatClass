package team05.watclass.model

data class User(
    val userId: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val email: String = "",
    val userType: String = "student",  // Default to student
    val createdAt: Long = System.currentTimeMillis()
)
