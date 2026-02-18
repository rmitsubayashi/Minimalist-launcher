package com.minimalistlauncher.data.applist

import com.minimalistlauncher.di.IODispatcher
import com.minimalistlauncher.ui.applist.HiddenApp
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject

class HiddenAppRepository @Inject constructor(
    private val roomHiddenAppDao: RoomHiddenAppDao,
    @IODispatcher
    private val dispatcher: CoroutineDispatcher
) {
    fun getHiddenApps(): Flow<List<HiddenApp>> {
        return roomHiddenAppDao.getAll().map { list ->
            list.map { roomHiddenApp ->
                HiddenApp(roomHiddenApp.id, roomHiddenApp.label, roomHiddenApp.packageName)
            }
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

    fun removeHiddenApp(hiddenApp: HiddenApp): Job {
        return CoroutineScope(dispatcher).launch {
            roomHiddenAppDao.delete(hiddenApp.databaseID)
        }
    }
}