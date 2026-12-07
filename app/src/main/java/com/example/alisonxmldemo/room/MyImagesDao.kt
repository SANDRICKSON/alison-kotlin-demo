package com.example.alisonxmldemo.room

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.alisonxmldemo.model.MyImages
import kotlinx.coroutines.flow.Flow

@Dao
interface MyImagesDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(myImages: MyImages)

    @Update
    suspend fun update(myImages: MyImages)

    @Delete
    suspend fun delete(myImages: MyImages)

    @Query("DELETE FROM my_images")
    suspend fun deleteAllImages()

    @Query("SELECT * FROM my_images ORDER BY imageId DESC")
    fun getAllImages(): Flow<List<MyImages>>
}
