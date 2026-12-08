package com.example.alisonxmldemo

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.alisonxmldemo.databinding.ActivityMainBinding
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class MainActivity : AppCompatActivity() {

    private val binding by lazy {
        ActivityMainBinding.inflate(layoutInflater)
    }

    private val baseUrl = "https://jsonplaceholder.typicode.com"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)
        supportActionBar?.title = "Posts"

        showPosts()
    }

    fun showPosts() {
        val retrofit = Retrofit.Builder()
            .baseUrl(baseUrl)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val retrofitApi: RetrofitAPI = retrofit.create(RetrofitAPI::class.java)

        val call: Call<List<Posts>> = retrofitApi.getAllPosts()

        call.enqueue(object : Callback<List<Posts>> {
            override fun onResponse(
                call: Call<List<Posts>>,
                response: Response<List<Posts>>
            ) {
                if (response.isSuccessful && response.body() != null) {
                    val postsList = response.body()!!
                    val postsAdapter = PostsAdapter(this@MainActivity, postsList)
                    binding.recyclerView.layoutManager = LinearLayoutManager(this@MainActivity)
                    binding.recyclerView.adapter = postsAdapter
                } else {
                    Toast.makeText(applicationContext, "Failed to load posts", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(
                call: Call<List<Posts>>,
                t: Throwable
            ) {
                Toast.makeText(applicationContext, t.localizedMessage, Toast.LENGTH_LONG).show()
            }
        })
    }
}
