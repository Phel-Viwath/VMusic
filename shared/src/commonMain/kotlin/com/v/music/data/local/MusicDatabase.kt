@file:Suppress("EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING")

package com.v.music.data.local

import androidx.room3.ConstructedBy
import androidx.room3.Database
import androidx.room3.RoomDatabase
import androidx.room3.RoomDatabaseConstructor
import com.v.music.data.entity.MusicEntity
import com.v.music.data.entity.PlaylistEntity
import com.v.music.data.entity.PlaylistSongEntity

@Database(
    entities = [MusicEntity::class, PlaylistEntity::class, PlaylistSongEntity::class],
    version = 1,
    exportSchema = true,
)
@ConstructedBy(MusicDatabaseConstructor::class)
abstract class MusicDatabase : RoomDatabase() {
    abstract fun favoriteDao(): FavoriteDao
    abstract fun playlistDao(): PlaylistDao
}

// Room generates the actual implementations
@Suppress("NO_ACTUAL_FOR_EXPECT")
expect object MusicDatabaseConstructor : RoomDatabaseConstructor<MusicDatabase> {
    override fun initialize(): MusicDatabase
}

fun getFavoriteDao(db: MusicDatabase): FavoriteDao = db.favoriteDao()
fun getPlaylistDao(db: MusicDatabase): PlaylistDao = db.playlistDao()