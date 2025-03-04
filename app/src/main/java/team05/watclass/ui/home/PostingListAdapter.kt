package team05.watclass.ui.home

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import team05.watclass.databinding.ItemPostingBinding
import team05.watclass.ui.home.models.Posting

class PostingListAdapter : RecyclerView.Adapter<PostingListAdapter.PostingViewHolder>() {

    private var postingList: List<Posting> = emptyList()

    fun submitList(postings: List<Posting>) {
        postingList = postings
        notifyDataSetChanged()
    }

    inner class PostingViewHolder(val binding: ItemPostingBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(posting: Posting) {
            binding.postingContent.text = posting.content
            // Optionally bind additional fields such as author.
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PostingViewHolder {
        val binding = ItemPostingBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return PostingViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PostingViewHolder, position: Int) {
        holder.bind(postingList[position])
    }

    override fun getItemCount(): Int = postingList.size
}
