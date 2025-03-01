//package team05.watclass.ui.addevent
//
//import androidx.lifecycle.LiveData
//import androidx.lifecycle.MutableLiveData
//import androidx.lifecycle.ViewModel
//
//class AddeventViewModel : ViewModel() {
//
//    private val _text = MutableLiveData<String>().apply {
//        value = "This is Add Event Fragment"
//    }
//    val text: LiveData<String> = _text
//}
package team05.watclass.ui.addevent

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class AddeventViewModel : ViewModel() {

    private val _eventName = MutableLiveData<String>()
    val eventName: LiveData<String> get() = _eventName

    private val _eventNote = MutableLiveData<String>()
    val eventNote: LiveData<String> get() = _eventNote

    private val _startDate = MutableLiveData<String>()
    val startDate: LiveData<String> get() = _startDate

    private val _startTime = MutableLiveData<String>()
    val startTime: LiveData<String> get() = _startTime

    private val _endDate = MutableLiveData<String>()
    val endDate: LiveData<String> get() = _endDate

    private val _endTime = MutableLiveData<String>()
    val endTime: LiveData<String> get() = _endTime

    fun setEventDetails(name: String, note: String, startD: String, startT: String, endD: String, endT: String) {
        _eventName.value = name
        _eventNote.value = note
        _startDate.value = startD
        _startTime.value = startT
        _endDate.value = endD
        _endTime.value = endT
    }
}
