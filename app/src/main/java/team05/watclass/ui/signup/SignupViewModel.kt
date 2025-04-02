package team05.watclass.ui.signup

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import team05.watclass.ui.signup.SignupRepository

class SignupViewModel(
    private val repository: SignupRepository
) : ViewModel() {

    fun registerUser(
        firstName: String,
        lastName: String,
        email: String,
        password: String,
        userType: String
    ): LiveData<Result<Boolean>> {
        return repository.registerUser(firstName, lastName, email, password, userType)
    }
}
