package com.minimalistlauncher.data.applist

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface RoomHiddenAppDao {

    @Insert
    suspend fun insert(hiddenApp: RoomHiddenApp)

    @Query("SELECT * FROM ${RoomHiddenApp.TABLE_NAME}")
    fun getAll(): Flow<List<RoomHiddenApp>>

    @Query("DELETE FROM ${RoomHiddenApp.TABLE_NAME} WHERE ${RoomHiddenApp.ID} == :id")
    suspend fun delete(id: Long)

    @Query("SELECT * FROM ${RoomHiddenApp.TABLE_NAME} WHERE ${RoomHiddenApp.ID} = :id LIMIT 1")
    suspend fun get(id: Long): RoomHiddenApp?

}