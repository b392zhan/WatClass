package team05.watclass.ui.addevent

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class AddeventViewModel : ViewModel() {

    private val _text = MutableLiveData<String>().apply {
        value = "This is Add Event Fragment"
    }
    val text: LiveData<String> = _text
}