package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        FavoriteTrackEntity::class,
        PlaylistEntity::class,
        PlaylistTrackCrossRef::class,
        ListeningHistoryEntity::class,
        FollowedArtistEntity::class,
        DownloadedTrackEntity::class,
        ImportedTrackEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class MusicFlowDatabase : RoomDatabase() {
    abstract fun musicDao(): MusicDao

    companion object {
        @Volatile
        private var INSTANCE: MusicFlowDatabase? = null

        fun getInstance(context: Context): MusicFlowDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    MusicFlowDatabase::class.java,
                    "musicflow_db"
                ).fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
