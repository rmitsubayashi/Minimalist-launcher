package com.minimalistlauncher.data.applist

import com.minimalistlauncher.ui.applist.AppListApp
import com.minimalistlauncher.ui.applist.AppListFolder
import com.minimalistlauncher.ui.applist.AppListItem
import javax.inject.Inject


class AppListRepository @Inject constructor(
    private val roomAppListDao: RoomAppListDao
) {
    // only includes user-generated items.
    // app-generated items like "other" folder are added in use case layer
    suspend fun getFoldersAndApps(): List<AppListItem> {
        val roomNodes = roomAppListDao.getAll()
        return nodeListToNodeTree(roomNodes)
    }

    private fun nodeListToNodeTree(nodes: List<RoomAppListNode>): List<AppListItem> {
        val roomNodeChildrenMap = mutableMapOf<Long, MutableList<RoomAppListNode>>()
        val rootNodes = mutableListOf<RoomAppListNode>()
        for (node in nodes) {
            if (node.parentID == null) {
                rootNodes.add(node)
                continue
            }

            roomNodeChildrenMap.getOrPut(node.parentID, { mutableListOf() }).add(node)
        }

        return rootNodes.map { node -> convertRoomNodeToEntityNode(node, roomNodeChildrenMap) }
    }

    private fun convertRoomNodeToEntityNode(node: RoomAppListNode, roomNodeChildrenMap: Map<Long, MutableList<RoomAppListNode>>): AppListItem {
        if (!node.isFolder()) {
            return AppListApp(node.id, node.label, node.appPackageName ?: throw RoomAppListNode.PackageNameNullInAppException())
        }

        val childrenEntities = roomNodeChildrenMap[node.id]?.let {
            it.map { child ->
                convertRoomNodeToEntityNode(child, roomNodeChildrenMap)
            }

        } ?: emptyList()

        return AppListFolder(node.id, node.label, childrenEntities)
    }

    suspend fun getFolders(): List<AppListItem> {
        val roomNodes = roomAppListDao.getAll()
        val folderNodes = roomNodes.filter { it.isFolder() }
        return nodeListToNodeTree(folderNodes)

    }

    suspend fun changeFolderName(folderID: Long, newFolderName: String) {
        val folder = roomAppListDao.get(folderID) ?: throw FolderDoesNotExistException(folderID)
        if (!folder.isFolder()) throw FolderDoesNotExistException(folderID)
        if (folder.label == newFolderName) return

        val adjacentFolders = roomAppListDao.getFolderContents(folder.parentID).filter { it.isFolder() }
        if (adjacentFolders.any { it.label == newFolderName }) {
            throw FolderExistsException(newFolderName)
        }

        val newFolder = folder.copy(label = newFolderName)
        roomAppListDao.update(newFolder)
    }

    class FolderDoesNotExistException(folderID: Long) : Exception() {
        override val message = folderID.toString()
    }

    suspend fun changeAppLabel(appID: Long, newAppLabel: String) {
        val app = roomAppListDao.get(appID) ?: throw AppDoesNotExistException(appID)
        if (app.isFolder()) throw AppDoesNotExistException(appID)
        if (app.label == newAppLabel) return

        val adjacentApps = roomAppListDao.getFolderContents(app.parentID).filter { !it.isFolder() }
        if (adjacentApps.any { it.label == newAppLabel }) {
            throw AppExistsException(newAppLabel)
        }

        val newApp = app.copy(label = newAppLabel)
        roomAppListDao.update(newApp)
    }

    class AppDoesNotExistException(appID: Long) : Exception() {
        override val message = appID.toString()
    }
    
    suspend fun addApp(folderID: Long?, appPackageName: String, appName: String) {
        val folderContents = roomAppListDao.getFolderContents(folderID)
        if (folderContents.any { it.appPackageName == appPackageName }) {
            throw AppExistsException(appPackageName)
        }

        roomAppListDao.insert(RoomAppListNode(folderID, appPackageName, appName))
    }

    class AppExistsException(appPackageName: String): Exception() {
        override val message = appPackageName
    }

    suspend fun addFolder(parentFolderID: Long?, folderName: String) {
        val folderContents = roomAppListDao.getFolderContents(parentFolderID)
        if (folderContents.any { it.label == folderName && it.isFolder() }) {
            throw FolderExistsException(folderName)
        }

        roomAppListDao.insert(RoomAppListNode(parentFolderID, null, folderName))
    }

    class FolderExistsException(folderName: String): Exception() {
        override val message = folderName
    }

    suspend fun remove(id: Long) {
        roomAppListDao.delete(id)
    }

    suspend fun getFolder(folderID: Long): AppListFolder? {
        val foldersAndApps = getFoldersAndApps()
        val result = MutableResultObject()
        searchFolder(folderID, foldersAndApps, result)
        return result.result
    }

    private data class MutableResultObject(
        var result: AppListFolder? = null
    )

    private fun searchFolder(folderID: Long, appListItems: List<AppListItem>, result: MutableResultObject) {
        if (result.result != null) return

        for (item in appListItems) {
            if (item is AppListFolder) {
                if (item.databaseID == folderID) {
                    result.result = item
                } else {
                    searchFolder(folderID, item.content, result)
                }
            }
        }
    }
}