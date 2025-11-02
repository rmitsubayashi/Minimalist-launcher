package com.minimalistlauncher.data.applist

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.minimalistlauncher.data.RoomDatabaseImpl
import com.minimalistlauncher.data.applist.RoomAppListNode.Companion.TABLE_NAME

@Entity(
    tableName = TABLE_NAME
)
data class RoomAppListNode(
    @ColumnInfo(name = PARENT_ID)
    val parentID: Long?,
    @ColumnInfo(name = APP_PACKAGE_NAME)
    val appPackageName: String?,
    @ColumnInfo(name = LABEL)
    val label: String,
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = ID)
    val id: Long = RoomDatabaseImpl.DEFAULT_ID
) {
    fun isFolder() = appPackageName == null

    class PackageNameNullInAppException : Exception()
    
    companion object {
        const val TABLE_NAME = "app_folder"
        const val ID = "ID"
        const val PARENT_ID = "parent_id"
        const val APP_PACKAGE_NAME = "app_package_name"
        const val LABEL = "label"
    }
}