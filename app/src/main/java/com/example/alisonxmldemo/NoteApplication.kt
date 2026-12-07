package com.example.alisonxmldemo

import android.app.Application
import com.example.alisonxmldemo.repository.MyImagesRepository
import com.example.alisonxmldemo.room.MyImagesDatabase

class NoteApplication : Application() {
    val database by lazy { MyImagesDatabase.getDatabase(this) }
    val repository by lazy { MyImagesRepository(database.myImagesDao()) }
}
