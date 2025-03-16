package team05.watclass.ui.profile

import android.app.Application
import android.content.Context
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import java.io.File

class ProfileViewModel(application: Application) : AndroidViewModel(application) {

    private val _userName = MutableLiveData<String>().apply { value = "" }
    val userName: LiveData<String> get() = _userName

    private val _userEmail = MutableLiveData<String>().apply { value = "" }
    val userEmail: LiveData<String> get() = _userEmail

    private val _isUserLoggedOut = MutableLiveData<Boolean>()
    val isUserLoggedOut: LiveData<Boolean> get() = _isUserLoggedOut

    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
    private val database: DatabaseReference = FirebaseDatabase.getInstance().getReference("users")

    private val _profileImageUri = MutableLiveData<Uri?>()
    val profileImageUri: LiveData<Uri?> get() = _profileImageUri

    private val authListener = FirebaseAuth.AuthStateListener { firebaseAuth ->
        _isUserLoggedOut.value = firebaseAuth.currentUser == null
    }

    init {
        auth.addAuthStateListener(authListener)
        fetchUserData()
        loadProfileImageFromLocal()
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

    private fun loadProfileImageFromLocal() {
        val userId = auth.currentUser?.uid ?: return

        val sharedPref = getApplication<Application>().getSharedPreferences(
            "user_prefs", Context.MODE_PRIVATE
        )

        val imageUriString = sharedPref.getString("${userId}_profile_image", null)

        if (imageUriString != null) {
            try {
                val uri = Uri.parse(imageUriString)
                val file = File(uri.path ?: "")
                if (file.exists()) {
                    _profileImageUri.value = uri
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun getUserId(): String? {
        return auth.currentUser?.uid
    }

    fun logout() {
        auth.signOut()
    }

    fun updateProfileImage(imageUri: Uri) {
        val userId = auth.currentUser?.uid ?: return
        val sharedPref = getApplication<Application>().getSharedPreferences(
            "user_prefs", Context.MODE_PRIVATE
        )
        with(sharedPref.edit()) {
            putString("${userId}_profile_image", imageUri.toString())
            apply()
        }
        com.bumptech.glide.Glide.get(getApplication()).clearMemory()
        Thread {
            com.bumptech.glide.Glide.get(getApplication()).clearDiskCache()
        }.start()
        _profileImageUri.value = imageUri
    }

    override fun onCleared() {
        super.onCleared()
        auth.removeAuthStateListener(authListener)
    }
}