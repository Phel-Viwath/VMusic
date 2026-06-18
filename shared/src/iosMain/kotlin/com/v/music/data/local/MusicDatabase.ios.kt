package com.v.music.data.local

import androidx.room3.RoomDatabaseConstructor

@Suppress(names = ["NO_ACTUAL_FOR_EXPECT"])
actual object MusicDatabaseConstructor :
    RoomDatabaseConstructor<MusicDatabase> {
    actual override fun initialize(): MusicDatabase {
        TODO("Not yet implemented")
    }
}