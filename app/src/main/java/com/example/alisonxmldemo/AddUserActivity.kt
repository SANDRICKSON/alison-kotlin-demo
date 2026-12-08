package com.example.alisonxmldemo

import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.alisonxmldemo.databinding.ActivityAddUserBinding
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase

class AddUserActivity : AppCompatActivity() {

    private val binding by lazy {
        ActivityAddUserBinding.inflate(layoutInflater)
    }

    private val database: FirebaseDatabase =
        FirebaseDatabase.getInstance()


    private val myReference : DatabaseReference = database.reference.child("my_users")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(binding.root)
        supportActionBar?.title = "Add User"
        binding.buttonAddUser.setOnClickListener {

            addUserToDatabase()
        }
    }

    fun addUserToDatabase(){
        val name: String = binding.editName.text.toString()
        val email: String = binding.editEmail.text.toString()
        val age: Int = binding.editAge.text.toString().toIntOrNull() ?: 0

        val id : String = myReference.push().key.toString()

        val user = Users(id,name,age,email)
        myReference.child(id).setValue(user).addOnCompleteListener {
            task ->
            if(task.isSuccessful){
                Toast.makeText(applicationContext,"user has been added to the database", Toast.LENGTH_SHORT).show()
                finish()
            }else{
                Toast.makeText(
                    applicationContext,task.exception.toString(), Toast.LENGTH_SHORT
                ).show()
            }
        }
    }
}