package com.minimalistlauncher.data.applist

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.minimalistlauncher.data.RoomDatabaseImpl
import com.minimalistlauncher.data.applist.RoomHiddenApp.Companion.TABLE_NAME


@Entity(
    tableName = TABLE_NAME
)
data class RoomHiddenApp(
    @ColumnInfo(name = PACKAGE_NAME)
    val packageName: String,
    @ColumnInfo(name = LABEL)
    val label: String,
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = ID)
    val id: Long = RoomDatabaseImpl.DEFAULT_ID
) {
    companion object {
        const val TABLE_NAME = "hidden_app"
        const val ID = "id"
        const val PACKAGE_NAME = "package_name"
        const val LABEL = "label"
    }
}