package team05.watclass.repository

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import team05.watclass.model.User

class UserRepository {
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
    private val database: DatabaseReference = FirebaseDatabase.getInstance().getReference("users")

    fun registerUser(firstName: String, lastName: String, email: String, password: String): LiveData<Result<FirebaseUser>> {
        val resultLiveData = MutableLiveData<Result<FirebaseUser>>()

        auth.createUserWithEmailAndPassword(email, password).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                val user = auth.currentUser
                if (user != null) {
                    saveUserToRealtimeDatabase(user.uid, firstName, lastName, email)
                    resultLiveData.value = Result.success(user)
                }
            } else {
                resultLiveData.value = Result.failure(task.exception ?: Exception("Sign-up failed"))
            }
        }
        return resultLiveData
    }

    private fun saveUserToRealtimeDatabase(userId: String, firstName: String, lastName: String, email: String) {
        val user = User(userId, firstName, lastName, email)
        database.child(userId).setValue(user)
    }
}
