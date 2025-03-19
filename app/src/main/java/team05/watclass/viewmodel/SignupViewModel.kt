package team05.watclass.ui.signup

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import team05.watclass.model.User

class SignupViewModel : ViewModel() {

    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
    private val database = FirebaseDatabase.getInstance().getReference("users")

    fun registerUser(firstName: String, lastName: String, email: String, password: String, userType: String): LiveData<Result<Boolean>> {
        val result = MutableLiveData<Result<Boolean>>()

        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val userId = auth.currentUser?.uid ?: return@addOnCompleteListener
                    val newUser = User(userId, firstName, lastName, email, userType = userType) // ✅ Save userType

                    database.child(userId).setValue(newUser).addOnSuccessListener {
                        result.value = Result.success(true)
                    }.addOnFailureListener { e ->
                        result.value = Result.failure(e)
                    }
                } else {
                    result.value = Result.failure(task.exception ?: Exception("Unknown error"))
                }
            }

        return result
    }
}
