package team05.watclass.ui.profile

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase

class ProfileViewModel : ViewModel() {

    private val _userName = MutableLiveData<String>().apply { value = "" }
    val userName: LiveData<String> get() = _userName

    private val _userEmail = MutableLiveData<String>().apply { value = "" }
    val userEmail: LiveData<String> get() = _userEmail

    private val _isUserLoggedOut = MutableLiveData<Boolean>()
    val isUserLoggedOut: LiveData<Boolean> get() = _isUserLoggedOut

    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
    private val database: DatabaseReference = FirebaseDatabase.getInstance().getReference("users")

    private val authListener = FirebaseAuth.AuthStateListener { firebaseAuth ->
        _isUserLoggedOut.value = firebaseAuth.currentUser == null
    }

    init {
        auth.addAuthStateListener(authListener)
        fetchUserData()
    }

    private fun fetchUserData() {
        val userId = auth.currentUser?.uid
        if (userId != null) {
            database.child(userId).get()
                .addOnSuccessListener { snapshot ->
                    if (snapshot.exists()) {
                        val firstName = snapshot.child("firstName").value?.toString() ?: "Unknown"
                        val lastName = snapshot.child("lastName").value?.toString() ?: "User"
                        val email = snapshot.child("email").value?.toString() ?: "No Email"

                        _userName.value = "$firstName $lastName"
                        _userEmail.value = email
                    } else {
                        _userName.value = ""
                        _userEmail.value = ""
                    }
                }
                .addOnFailureListener {
                    _userName.value = "Error Loading Name"
                    _userEmail.value = "Error Loading Email"
                }
        } else {
            _userName.value = "Not Logged In"
            _userEmail.value = "Not Logged In"
        }
    }

    fun logout() {
        auth.signOut()
    }

    override fun onCleared() {
        super.onCleared()
        auth.removeAuthStateListener(authListener)
    }
}
