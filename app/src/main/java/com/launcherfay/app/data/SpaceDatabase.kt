package com.launcherfay.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.launcherfay.app.model.AppLink
import com.launcherfay.app.model.RecentAppEntity
import com.launcherfay.app.model.Space

@Database(
    entities = [Space::class, AppLink::class, RecentAppEntity::class],
    version = 5,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class SpaceDatabase : RoomDatabase() {
    abstract fun spaceDao(): SpaceDao

    companion object {
        @Volatile
        private var INSTANCE: SpaceDatabase? = null

        fun getDatabase(context: Context): SpaceDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    SpaceDatabase::class.java,
                    "space_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
