package team05.watclass.ui.signup

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class SignupViewModel : ViewModel() {

    private val _text = MutableLiveData<String>().apply {
        value = "This is sign-up Fragment"
    }
    val text: LiveData<String> = _text
}
