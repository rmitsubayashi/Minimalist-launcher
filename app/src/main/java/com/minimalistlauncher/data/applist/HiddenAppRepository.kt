package com.minimalistlauncher.data.applist

import com.minimalistlauncher.di.IODispatcher
import com.minimalistlauncher.ui.applist.HiddenApp
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import javax.inject.Inject

class HiddenAppRepository @Inject constructor(
    private val roomHiddenAppDao: RoomHiddenAppDao,
    @IODispatcher
    private val dispatcher: CoroutineDispatcher
) {
    suspend fun getHiddenApps(): List<HiddenApp> {
        return roomHiddenAppDao.getAll().map { roomObject ->
            HiddenApp(roomObject.id, roomObject.label, roomObject.packageName)
        }
    }

    fun addHiddenApp(defaultAppLabel: String, packageName: String) {
        val hiddenApp = RoomHiddenApp(
            packageName = packageName,
            label = defaultAppLabel
        )
        CoroutineScope(dispatcher).launch {
            roomHiddenAppDao.insert(hiddenApp)
        }
    }

    fun removeHiddenApp(hiddenApp: HiddenApp) {
        CoroutineScope(dispatcher).launch {
            roomHiddenAppDao.delete(hiddenApp.databaseID)
        }
    }
}