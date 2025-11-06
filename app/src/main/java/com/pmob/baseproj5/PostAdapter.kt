package com.pmob.baseproj5

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

class PostAdapter(
    private val posts: List<Post>,
    private val onPostClick: (Post) -> Unit,
    private val onLikeClick: (Post) -> Unit,
    private val onCommentClick: (Post) -> Unit,
    private val onShareClick: (Post) -> Unit,
    private val onMenuClick: (Post) -> Unit
) : RecyclerView.Adapter<PostAdapter.PostViewHolder>() {

    inner class PostViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val userAvatar: ImageView = itemView.findViewById(R.id.ivUserAvatar)
        val username: TextView = itemView.findViewById(R.id.tvUsername)
        val timestamp: TextView = itemView.findViewById(R.id.tvTimestamp)
        val postImage: ImageView = itemView.findViewById(R.id.ivPostImage)
        val caption: TextView = itemView.findViewById(R.id.tvCaption)
        val btnLike: ImageButton = itemView.findViewById(R.id.btnLike)
        val btnComment: ImageButton = itemView.findViewById(R.id.btnComment)
        val btnShare: ImageButton = itemView.findViewById(R.id.btnShare)
        val btnMenu: ImageButton = itemView.findViewById(R.id.btnMenu)
        val tvLikeCount: TextView = itemView.findViewById(R.id.tvLikeCount)

        fun bind(post: Post) {
            // Load avatar - use URI if available, otherwise use resource
            if (post.avatarUri != null) {
                Glide.with(itemView.context)
                    .load(post.avatarUri)
                    .placeholder(R.drawable.ic_avatar_placeholder)
                    .circleCrop()
                    .into(userAvatar)
            } else if (post.userAvatar != 0) {
                Glide.with(itemView.context)
                    .load(post.userAvatar)
                    .placeholder(R.drawable.ic_avatar_placeholder)
                    .circleCrop()
                    .into(userAvatar)
            } else {
                userAvatar.setImageResource(R.drawable.ic_avatar_placeholder)
            }

            // Load post image - use URI if available, otherwise use resource
            if (post.imageUri != null) {
                Glide.with(itemView.context)
                    .load(post.imageUri)
                    .placeholder(R.drawable.ic_image_placeholder)
                    .centerCrop()
                    .into(postImage)
            } else if (post.postImage != 0) {
                Glide.with(itemView.context)
                    .load(post.postImage)
                    .placeholder(R.drawable.ic_image_placeholder)
                    .centerCrop()
                    .into(postImage)
            } else {
                postImage.setImageResource(R.drawable.ic_image_placeholder)
            }

            username.text = post.username
            timestamp.text = post.timestamp
            caption.text = post.caption
            tvLikeCount.text = "${post.likeCount} likes"

            // Update like button appearance
            if (post.isLiked) {
                btnLike.setImageResource(R.drawable.ic_favorite_filled)
            } else {
                btnLike.setImageResource(R.drawable.ic_favorite_border)
            }

            // Click listeners
            itemView.setOnClickListener { onPostClick(post) }
            btnLike.setOnClickListener { onLikeClick(post) }
            btnComment.setOnClickListener { onCommentClick(post) }
            btnShare.setOnClickListener { onShareClick(post) }
            btnMenu.setOnClickListener { onMenuClick(post) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PostViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_post, parent, false)
        return PostViewHolder(view)
    }

    override fun onBindViewHolder(holder: PostViewHolder, position: Int) {
        holder.bind(posts[position])
    }

    override fun getItemCount(): Int = posts.size
}