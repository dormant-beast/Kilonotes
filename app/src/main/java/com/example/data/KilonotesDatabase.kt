package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

@Database(
    entities = [
        FolderEntity::class,
        NoteEntity::class,
        StudyCardEntity::class,
        TagEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class KilonotesDatabase : RoomDatabase() {
    abstract fun folderDao(): FolderDao
    abstract fun noteDao(): NoteDao
    abstract fun studyCardDao(): StudyCardDao
    abstract fun tagDao(): TagDao

    companion object {
        @Volatile
        private var INSTANCE: KilonotesDatabase? = null

        val moshi: Moshi by lazy {
            Moshi.Builder()
                .addLast(KotlinJsonAdapterFactory())
                .build()
        }

        private val pageListType = Types.newParameterizedType(List::class.java, NotePage::class.java)
        val pagesAdapter by lazy { moshi.adapter<List<NotePage>>(pageListType) }

        fun getInstance(context: Context): KilonotesDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    KilonotesDatabase::class.java,
                    "kilonotes_db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
