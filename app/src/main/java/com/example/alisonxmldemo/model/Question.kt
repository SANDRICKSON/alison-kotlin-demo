package com.example.alisonxmldemo.model

data class Question(
    val id: Int,
    val questionText: String,
    val imageResId: Int?,
    val options: List<String>,
    val correctOptionIndex: Int
)
