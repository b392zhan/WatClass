package team05.watclass.ui.signup

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import team05.watclass.model.User

class SignupRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val database: FirebaseDatabase = FirebaseDatabase.getInstance()
) {

    fun registerUser(
        firstName: String,
        lastName: String,
        email: String,
        password: String,
        userType: String
    ): LiveData<Result<Boolean>> {
        val result = MutableLiveData<Result<Boolean>>()

        // ✅ Ensure no user is signed in before creating a new one
        if (auth.currentUser != null) {
            auth.signOut()
        }

        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val userId = auth.currentUser?.uid ?: return@addOnCompleteListener
                    val newUser = User(userId, firstName, lastName, email, userType)

                    database.getReference("users").child(userId).setValue(newUser)
                        .addOnSuccessListener {
                            result.value = Result.success(true)
                        }
                        .addOnFailureListener { e ->
                            result.value = Result.failure(e)
                        }
                } else {
                    result.value = Result.failure(task.exception ?: Exception("Unknown error"))
                }
            }

        return result
    }

}
