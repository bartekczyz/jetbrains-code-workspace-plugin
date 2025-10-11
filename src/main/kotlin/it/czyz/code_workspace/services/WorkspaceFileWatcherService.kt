package it.czyz.code_workspace.services

import com.intellij.openapi.Disposable
import com.intellij.openapi.components.Service
import com.intellij.openapi.project.Project
import com.intellij.openapi.vfs.VirtualFileManager
import it.czyz.code_workspace.listeners.WorkspaceFileListener

/**
 * Service that manages the workspace file watcher.
 * Automatically registers a listener to watch for .code-workspace file changes.
 */
@Service(Service.Level.PROJECT)
class WorkspaceFileWatcherService(private val project: Project) : Disposable {

    private val fileListener = WorkspaceFileListener(project)

    init {
        // Register the file listener
        VirtualFileManager.getInstance().addAsyncFileListener(fileListener, this)
    }

    override fun dispose() {
        // Cleanup handled automatically by the listener disposable parent
    }

    companion object {
        fun getInstance(project: Project): WorkspaceFileWatcherService {
            return project.getService(WorkspaceFileWatcherService::class.java)
        }
    }
}
