package team05.watclass.model

data class User(
    val userId: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val email: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
