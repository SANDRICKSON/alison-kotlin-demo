package com.example.alisonxmldemo.room

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.alisonxmldemo.model.MyImages

@Database(entities = [MyImages::class], version = 1, exportSchema = false)
abstract class MyImagesDatabase : RoomDatabase() {
    abstract fun myImagesDao(): MyImagesDao

    companion object {
        @Volatile
        private var INSTANCE: MyImagesDatabase? = null

        fun getDatabase(context: Context): MyImagesDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    MyImagesDatabase::class.java,
                    "my_album"
                )
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
