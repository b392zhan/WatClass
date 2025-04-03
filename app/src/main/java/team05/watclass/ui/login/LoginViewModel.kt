package team05.watclass.ui.login

import androidx.lifecycle.*
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.launch
import team05.watclass.ui.login.LoginRepository

class LoginViewModel(
    private val repository: LoginRepository
) : ViewModel() {

    private val _loginResult = MutableLiveData<Result<Boolean>>()
    val loginResult: LiveData<Result<Boolean>> get() = _loginResult

    fun login(email: String, password: String) {
        viewModelScope.launch {
            val result = repository.login(email, password)
            _loginResult.value = result
        }
    }
}
