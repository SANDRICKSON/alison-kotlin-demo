package com.example.alisonxmldemo

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.alisonxmldemo.databinding.ActivityMainBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class MainActivity : AppCompatActivity() {

    private val binding by lazy {
        ActivityMainBinding.inflate(layoutInflater)
    }

    private val database: FirebaseDatabase =
        FirebaseDatabase.getInstance()

    private val reference: DatabaseReference =
        database.reference.child("my_users")

    lateinit var usersAdapter: UsersAdapter
    var userList = ArrayList<Users>()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)

        binding.floatingActionButton.setOnClickListener {
            val intent = Intent(this, AddUserActivity::class.java)
            startActivity(intent)
        }

        ItemTouchHelper(object : ItemTouchHelper.SimpleCallback(
            0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT
        ){
            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean {
                return false
            }

            override fun onSwiped(
                viewHolder: RecyclerView.ViewHolder,
                direction: Int
            ) {
                val id = usersAdapter.getUserId(viewHolder.bindingAdapterPosition)
                reference.child(id).removeValue()
                Toast.makeText(applicationContext,"User was deleted", Toast.LENGTH_SHORT).show()
            }

        }
        ).attachToRecyclerView(binding.recyclerView)
        retrieveDataFromFirebase()

    }


    fun retrieveDataFromFirebase(){
       reference.addValueEventListener(object : ValueEventListener {
           override fun onDataChange(snapshot: DataSnapshot) {
               userList.clear()
               for(eachUser in snapshot.children){
                   val user = eachUser.getValue(Users::class.java)
                   if(user!=null){
                       println(user.userId)
                       println(user.userName)
                       println(user.userAge)
                       println(user.userEmail)
                       userList.add(user)
                   }
               }
               usersAdapter = UsersAdapter(this@MainActivity,userList)
               binding.recyclerView.layoutManager = LinearLayoutManager(this@MainActivity)
               binding.recyclerView.adapter = usersAdapter
           }

           override fun onCancelled(error: DatabaseError) {
               // Handle database error
           }
       })


    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_delete_all,menu)

        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if(item.itemId==R.id.deleteAll){
            showDialogMessage()
        } else if (item.itemId == R.id.signOut) {
            FirebaseAuth.getInstance().signOut()
            val intent = Intent(this, LoginActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
            startActivity(intent)
            finish()
        }
        return super.onOptionsItemSelected(item)
    }

    fun showDialogMessage(){
        val alertDialog = AlertDialog.Builder(this)
        alertDialog.setTitle("Delete All Users")
        alertDialog.setMessage("Are you sure you want to delete all users?")
        alertDialog.setPositiveButton("Yes") { dialog, _ ->
            reference.removeValue().addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    Toast.makeText(applicationContext, "All users have been deleted", Toast.LENGTH_SHORT).show()
                }
            }
            dialog.dismiss()
        }
        alertDialog.setNegativeButton("No") { dialog, _ ->
            dialog.dismiss()
        }
        alertDialog.create().show()
    }
}
