package it.czyz.code_workspace.models

import com.intellij.openapi.components.BaseState
import com.intellij.util.xmlb.annotations.XCollection

/**
 * Configuration state for the workspace.
 * Persisted using IntelliJ Platform's state persistence mechanism.
 */
class WorkspaceConfig : BaseState() {

    @get:XCollection(style = XCollection.Style.v2)
    var folders by list<WorkspaceFolder>()

    /**
     * Additional settings for future extensibility
     * (e.g., workspace-specific configurations, exclusions, etc.)
     */
    @get:XCollection(style = XCollection.Style.v2)
    var settings by map<String, String>()

    /**
     * Adds a folder to the workspace if it doesn't already exist
     */
    fun addFolder(folder: WorkspaceFolder) {
        if (!folders.any { it.path == folder.path }) {
            folders = (folders + folder).toMutableList()
            incrementModificationCount()
        }
    }

    /**
     * Removes a folder from the workspace by path
     */
    fun removeFolder(path: String) {
        val newFolders = folders.filterNot { it.path == path }.toMutableList()
        if (newFolders.size != folders.size) {
            folders = newFolders
            incrementModificationCount()
        }
    }

    /**
     * Checks if a folder with the given path exists in the workspace
     */
    fun hasFolder(path: String): Boolean {
        return folders.any { it.path == path }
    }

    /**
     * Clears all folders from the workspace
     */
    fun clear() {
        if (folders.isNotEmpty()) {
            folders = mutableListOf()
            incrementModificationCount()
        }
    }
}
