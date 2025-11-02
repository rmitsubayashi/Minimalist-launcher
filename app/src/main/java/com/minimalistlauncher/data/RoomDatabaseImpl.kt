package com.minimalistlauncher.data

import androidx.room.Database
import androidx.room.RoomDatabase
import com.minimalistlauncher.data.applist.RoomAppListDao
import com.minimalistlauncher.data.applist.RoomAppListNode
import com.minimalistlauncher.data.applist.RoomHiddenApp
import com.minimalistlauncher.data.applist.RoomHiddenAppDao

@Database(entities = [RoomAppListNode::class, RoomHiddenApp::class], version = 1)
abstract class RoomDatabaseImpl : RoomDatabase() {
    abstract fun getAppListDao(): RoomAppListDao
    abstract fun getHiddenAppDao(): RoomHiddenAppDao

    companion object {
        const val DATABASE_NAME = "db"
        const val DEFAULT_ID = 0L
    }
}