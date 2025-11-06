package com.example.cindrapost5

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.cindrapost5.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var postAdapter: PostAdapter
    private lateinit var storyAdapter: StoryAdapter
    private val postList = mutableListOf<Post>()

    private val addPostLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == RESULT_OK) {
                val data = result.data
                val nama = data?.getStringExtra("nama") ?: ""
                val caption = data?.getStringExtra("caption") ?: ""
                val imageUri = data?.getStringExtra("imageUri") ?: ""
                val uri = Uri.parse(imageUri)

                postList.add(0, Post(uri, nama, uri, caption))
                postAdapter.notifyItemInserted(0)
                binding.postRecyclerView.scrollToPosition(0)
            }
        }

    private val editPostLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                val data = result.data
                val newCaption = data?.getStringExtra("newCaption") ?: ""
                val newImageUri = data?.getStringExtra("newImageUri") ?: ""
                val position = data?.getIntExtra("position", -1) ?: -1

                if (position != -1) {
                    val post = postList[position]
                    post.caption = newCaption
                    post.postImageUri =
                        if (newImageUri.isNotEmpty()) Uri.parse(newImageUri) else post.postImageUri

                    postAdapter.notifyItemChanged(position)
                }
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // ✅ tombol tambah post
        binding.btnAddPost.setOnClickListener {
            val intent = Intent(this, AddPostActivity::class.java)
            addPostLauncher.launch(intent)
        }

        // ✅ daftar story (INI SUDAH MATCH DENGAN GAMBAR YANG ADA)
        val storyList = listOf(
            Story(R.drawable.nailong, "nailong"),
            Story(R.drawable.bernard, "bernard"),
            Story(R.drawable.c, "c"),
            Story(R.drawable.cheesecake, "cheesecake"),
            Story(R.drawable.edy, "edy"),
            Story(R.drawable.krong, "krong"),
            Story(R.drawable.kura, "kura"),
            Story(R.drawable.loopy, "loopy")
        )

        storyAdapter = StoryAdapter(storyList)
        binding.storyRecyclerView.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        binding.storyRecyclerView.adapter = storyAdapter

        // ✅ POST DEFAULT (SEMUA GAMBAR ADA DI DRAWABLE)
        postList.addAll(
            listOf(
                Post(
                    Uri.parse("android.resource://$packageName/${R.drawable.nailong}"),
                    "nailong",
                    Uri.parse("android.resource://$packageName/${R.drawable.nailong}"),
                    "Lucunyaa!"
                ),
                Post(
                    Uri.parse("android.resource://$packageName/${R.drawable.bernard}"),
                    "bernard",
                    Uri.parse("android.resource://$packageName/${R.drawable.bernard}"),
                    "Heii dari Bernard!"
                ),
                Post(
                    Uri.parse("android.resource://$packageName/${R.drawable.c}"),
                    "c",
                    Uri.parse("android.resource://$packageName/${R.drawable.c}"),
                    "Halo dari C!"
                ),
                Post(
                    Uri.parse("android.resource://$packageName/${R.drawable.cheesecake}"),
                    "cheesecake",
                    Uri.parse("android.resource://$packageName/${R.drawable.cheesecake}"),
                    "Maniss banget!"
                )
            )
        )

        // ✅ adapter post
        postAdapter = PostAdapter(
            postList,
            onEdit = { post, position ->
                val intent = Intent(this, EditPostActivity::class.java)
                intent.putExtra("position", position)
                intent.putExtra("imageUri", post.postImageUri.toString())
                intent.putExtra("caption", post.caption)
                editPostLauncher.launch(intent)
            },
            onDelete = { position ->
                postList.removeAt(position)
                postAdapter.notifyItemRemoved(position)
            }
        )

        binding.postRecyclerView.layoutManager = LinearLayoutManager(this)
        binding.postRecyclerView.adapter = postAdapter
    }
}
