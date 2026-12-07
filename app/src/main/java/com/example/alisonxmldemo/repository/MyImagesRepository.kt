package com.example.alisonxmldemo.repository

import androidx.annotation.WorkerThread
import com.example.alisonxmldemo.model.MyImages
import com.example.alisonxmldemo.room.MyImagesDao
import kotlinx.coroutines.flow.Flow

class MyImagesRepository(private val myImagesDao: MyImagesDao) {
    val myAllImages: Flow<List<MyImages>> = myImagesDao.getAllImages()

    @WorkerThread
    suspend fun insert(myImages: MyImages) {
        myImagesDao.insert(myImages)
    }

    @WorkerThread
    suspend fun update(myImages: MyImages) {
        myImagesDao.update(myImages)
    }

    @WorkerThread
    suspend fun delete(myImages: MyImages) {
        myImagesDao.delete(myImages)
    }

    @WorkerThread
    suspend fun deleteAllImages() {
        myImagesDao.deleteAllImages()
    }
}
