package com.pmob.baseproj5

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton

class MainActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var postAdapter: PostAdapter
    private lateinit var fabAddPost: FloatingActionButton

    companion object {
        private const val TAG = "MainActivity"

        // Static list to persist posts across activity lifecycle
        val postList = mutableListOf<Post>()

        // Initialize with sample data only once
        fun initializeSamplePosts() {
            if (postList.isEmpty()) {
                Log.d(TAG, "Initializing sample posts")
                postList.addAll(
                    listOf(
                        Post(
                            id = 1,
                            username = "intan_dwi",
                            userAvatar = R.drawable.ic_avatar_placeholder,
                            postImage = R.drawable.ic_image_placeholder,
                            caption = "Liburu ke partai 🏃",
                            timestamp = "2 jam yang lalu",
                            likeCount = 45
                        ),
                        Post(
                            id = 2,
                            username = "minda_04",
                            userAvatar = R.drawable.ic_avatar_placeholder,
                            postImage = R.drawable.ic_image_placeholder,
                            caption = "Hari yang menyenangkan! 🍽️",
                            timestamp = "5 jam yang lalu",
                            likeCount = 128
                        ),
                        Post(
                            id = 3,
                            username = "niki_community",
                            userAvatar = R.drawable.ic_avatar_placeholder,
                            postImage = R.drawable.ic_image_placeholder,
                            caption = "Liburu dulu aja 👋",
                            timestamp = "1 hari yang lalu",
                            likeCount = 89
                        )
                    )
                )
                Log.d(TAG, "Sample posts initialized. Total: ${postList.size}")
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        Log.d(TAG, "onCreate called")

        // Initialize sample posts if empty
        initializeSamplePosts()

        // Initialize views
        recyclerView = findViewById(R.id.rvPosts)
        fabAddPost = findViewById(R.id.fabAddPost)

        // Setup RecyclerView
        setupRecyclerView()

        // Setup FAB for adding new post
        fabAddPost.setOnClickListener {
            Log.d(TAG, "FAB clicked, opening DetailActivity")
            val intent = Intent(this, DetailActivity::class.java)
            startActivity(intent)
        }

        Log.d(TAG, "onCreate finished. Total posts: ${postList.size}")
    }

    private fun setupRecyclerView() {
        Log.d(TAG, "Setting up RecyclerView")

        recyclerView.layoutManager = LinearLayoutManager(this)

        postAdapter = PostAdapter(
            posts = postList,
            onPostClick = { post ->
                val intent = Intent(this, DetailActivity::class.java)
                intent.putExtra("POST_ID", post.id)
                startActivity(intent)
            },
            onLikeClick = { post ->
                toggleLike(post)
            },
            onCommentClick = { post ->
                Toast.makeText(this, "Comment on ${post.username}'s post", Toast.LENGTH_SHORT).show()
            },
            onShareClick = { post ->
                sharePost(post)
            },
            onMenuClick = { post ->
                Toast.makeText(this, "Menu for ${post.username}'s post", Toast.LENGTH_SHORT).show()
            }
        )

        recyclerView.adapter = postAdapter
        Log.d(TAG, "RecyclerView setup complete. Adapter item count: ${postAdapter.itemCount}")
    }

    private fun toggleLike(post: Post) {
        post.isLiked = !post.isLiked
        post.likeCount = if (post.isLiked) post.likeCount + 1 else post.likeCount - 1
        postAdapter.notifyDataSetChanged()

        val message = if (post.isLiked) "Liked!" else "Unliked"
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    private fun sharePost(post: Post) {
        val shareIntent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, "${post.username}: ${post.caption}")
            type = "text/plain"
        }
        startActivity(Intent.createChooser(shareIntent, "Share via"))
    }

    override fun onResume() {
        super.onResume()
        Log.d(TAG, "onResume called. Total posts: ${postList.size}")

        // Refresh adapter when returning from DetailActivity
        postAdapter.notifyDataSetChanged()

        Log.d(TAG, "Adapter notified. Adapter item count: ${postAdapter.itemCount}")

        // Scroll to top to show newest post
        if (postList.isNotEmpty()) {
            recyclerView.scrollToPosition(0)
            Log.d(TAG, "Scrolled to position 0")
        }
    }

    override fun onStart() {
        super.onStart()
        Log.d(TAG, "onStart called. Total posts: ${postList.size}")
    }
}