package team05.watclass.ui.home.courseDetail

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
//import com.bumptech.glide.Glide
import team05.watclass.R
import team05.watclass.model.User

class ClassmateAdapter(private val classmates: List<User>) :
    RecyclerView.Adapter<ClassmateAdapter.ClassmateViewHolder>() {

    class ClassmateViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val nameTextView: TextView = view.findViewById(R.id.classmateName)
        val emailTextView: TextView = view.findViewById(R.id.classmateEmail)
        val profileImageView: ImageView = view.findViewById(R.id.classmateProfilePic)

        fun bind(user: User) {
            nameTextView.text = "${user.firstName} ${user.lastName}"
            emailTextView.text = user.email

            // If profile picture URL exists, load it using Glide
//            Glide.with(profileImageView.context)
//                .load("https://ui-avatars.com/api/?name=${user.firstName}+${user.lastName}") // Placeholder
//                .placeholder(R.drawable.ic_profile_placeholder) // Default image
//                .into(profileImageView)
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ClassmateViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_classmate, parent, false)
        return ClassmateViewHolder(view)
    }

    override fun onBindViewHolder(holder: ClassmateViewHolder, position: Int) {
        holder.bind(classmates[position])
    }

    override fun getItemCount(): Int = classmates.size
}
