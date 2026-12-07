package com.example.alisonxmldemo.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "my_images")
data class MyImages(
    val imageTitle: String,
    val imageDescription: String,
    val imageAsString: String
) {
    @PrimaryKey(autoGenerate = true)
    var imageId: Int = 0
}
