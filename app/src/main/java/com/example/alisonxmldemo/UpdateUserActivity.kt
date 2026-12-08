package com.example.alisonxmldemo

import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.alisonxmldemo.databinding.ActivityUpdateUserBinding
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase

class UpdateUserActivity : AppCompatActivity() {

    private val binding by lazy {
        ActivityUpdateUserBinding.inflate(layoutInflater)
    }

    val database: FirebaseDatabase = FirebaseDatabase.getInstance()
    val myReference : DatabaseReference = database.reference.child("my_users")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(binding.root)
        supportActionBar?.title = "Update User"
        getAndSetData()


        binding.buttonUpdateUser.setOnClickListener {
            updateData()
        }

    }

    fun getAndSetData(){
        val name = intent.getStringExtra("name")
        val age = intent.getIntExtra("age",0).toString()
        val email = intent.getStringExtra("email")

        binding.editUpdateName.setText(name)
        binding.editUpdateAge.setText(age)
        binding.editUpdateEmail.setText(email)
    }

    fun updateData(){
        val updatedName = binding.editUpdateName.text.toString()
        val updatedAge = binding.editUpdateAge.text.toString().toIntOrNull() ?: 0
        val updatedEmail= binding.editUpdateEmail.text.toString()
        val userId = intent.getStringExtra("id").toString()

        val userMap = mutableMapOf<String, Any>()
        userMap["userId"] = userId
        userMap["userName"] = updatedName
        userMap["userAge"] = updatedAge
        userMap["userEmail"] = updatedEmail
        myReference.child(userId).updateChildren(userMap).addOnCompleteListener {
            task ->
            if(task.isSuccessful){
                Toast.makeText(applicationContext,"The user updated", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }
}