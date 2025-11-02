package com.minimalistlauncher.data.applist

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update

@Dao
interface RoomAppListDao {
    @Insert
    suspend fun insert(node: RoomAppListNode)

    @Query("DELETE FROM ${RoomAppListNode.TABLE_NAME} WHERE ${RoomAppListNode.ID} == :id")
    suspend fun delete(id: Long)

    @Query("SELECT * FROM ${RoomAppListNode.TABLE_NAME}")
    suspend fun getAll(): List<RoomAppListNode>

    @Query("SELECT * FROM ${RoomAppListNode.TABLE_NAME} WHERE ${RoomAppListNode.ID} = :id LIMIT 1")
    suspend fun get(id: Long): RoomAppListNode?

    @Query("SELECT * FROM ${RoomAppListNode.TABLE_NAME} WHERE ${RoomAppListNode.PARENT_ID} == :id")
    suspend fun getFolderContents(id: Long?): List<RoomAppListNode>

    @Update
    suspend fun update(node: RoomAppListNode)

}