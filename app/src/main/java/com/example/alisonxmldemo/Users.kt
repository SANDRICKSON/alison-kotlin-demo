package com.example.alisonxmldemo

import com.google.firebase.database.IgnoreExtraProperties

@IgnoreExtraProperties
data class Users(
    val userId: String = "",
    val userName: String = "",
    val userAge: Any? = 0,
    val userEmail: String = ""
)
