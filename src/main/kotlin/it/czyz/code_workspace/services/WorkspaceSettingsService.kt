package it.czyz.code_workspace.services

import com.intellij.openapi.components.*
import com.intellij.openapi.project.Project
import it.czyz.code_workspace.models.WorkspaceConfig
import it.czyz.code_workspace.models.WorkspaceFolder

/**
 * Service for managing workspace settings at the project level.
 * Persists workspace configuration to .idea/codeWorkspace.xml
 */
@Service(Service.Level.PROJECT)
@State(
    name = "CodeWorkspaceSettings",
    storages = [Storage("codeWorkspace.xml")]
)
class WorkspaceSettingsService : PersistentStateComponent<WorkspaceConfig> {

    private var state = WorkspaceConfig()

    override fun getState(): WorkspaceConfig = state

    override fun loadState(state: WorkspaceConfig) {
        this.state = state
    }

    /**
     * Adds a folder to the workspace
     */
    fun addFolder(folder: WorkspaceFolder) {
        state.addFolder(folder)
    }

    /**
     * Removes a folder from the workspace by path
     */
    fun removeFolder(path: String) {
        state.removeFolder(path)
    }

    /**
     * Gets all folders in the workspace
     */
    fun getFolders(): List<WorkspaceFolder> = state.folders.toList()

    /**
     * Checks if a folder with the given path exists
     */
    fun hasFolder(path: String): Boolean = state.hasFolder(path)

    /**
     * Clears all folders from the workspace
     */
    fun clearFolders() {
        state.clear()
    }

    companion object {
        /**
         * Gets the service instance for the given project
         */
        fun getInstance(project: Project): WorkspaceSettingsService {
            return project.service<WorkspaceSettingsService>()
        }
    }
}
