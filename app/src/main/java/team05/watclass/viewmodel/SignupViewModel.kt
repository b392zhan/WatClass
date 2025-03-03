package team05.watclass.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseUser
import team05.watclass.repository.UserRepository

class SignupViewModel : ViewModel() {
    private val repository = UserRepository()

    fun registerUser(firstName: String, lastName: String, email: String, password: String): LiveData<Result<FirebaseUser>> {
        return repository.registerUser(firstName, lastName, email, password)
    }
}
