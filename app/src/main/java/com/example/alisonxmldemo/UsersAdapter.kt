package com.example.alisonxmldemo

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.alisonxmldemo.databinding.UsersItemBinding


class UsersAdapter(var context: Context,var userList : ArrayList<Users>) : RecyclerView.Adapter<UsersAdapter.UserViewHolder>(){
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): UserViewHolder {
        val binding = UsersItemBinding.inflate(LayoutInflater.from(parent.context),parent,false)
        return UserViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: UserViewHolder,
        position: Int
    ) {
        val ageInt = when (val age = userList[position].userAge) {
            is Number -> age.toInt()
            is String -> age.toIntOrNull() ?: 0
            else -> 0
        }

        holder.adapterBinding.textViewName.text = userList[position].userName
        holder.adapterBinding.textViewAge.text = ageInt.toString()
        holder.adapterBinding.textViewEmail.text = userList[position].userEmail

        holder.adapterBinding.linearLayout.setOnClickListener {
            val intent = Intent(context, UpdateUserActivity::class.java)
            intent.putExtra("id", userList[position].userId)
            intent.putExtra("name", userList[position].userName)
            intent.putExtra("age", ageInt)
            intent.putExtra("email", userList[position].userEmail)
            context.startActivity(intent)
        }
    }

    override fun getItemCount(): Int {
        return userList.size
    }

    fun getUserId(position: Int) : String{
        return userList[position].userId
    }

    inner class UserViewHolder(val adapterBinding: UsersItemBinding) : RecyclerView.ViewHolder(adapterBinding.root)

}