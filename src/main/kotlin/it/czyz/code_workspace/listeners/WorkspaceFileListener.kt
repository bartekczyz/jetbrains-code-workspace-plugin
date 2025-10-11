package it.czyz.code_workspace.listeners

import com.intellij.ide.projectView.ProjectView
import com.intellij.notification.NotificationGroupManager
import com.intellij.notification.NotificationType
import com.intellij.openapi.project.Project
import com.intellij.openapi.vfs.AsyncFileListener
import com.intellij.openapi.vfs.VirtualFile
import com.intellij.openapi.vfs.newvfs.events.VFileEvent
import it.czyz.code_workspace.services.WorkspaceFileService
import it.czyz.code_workspace.services.WorkspaceSettingsService
import java.io.File

/**
 * Listens for changes to .code-workspace files and automatically reloads them.
 */
class WorkspaceFileListener(private val project: Project) : AsyncFileListener {

    override fun prepareChange(events: MutableList<out VFileEvent>): AsyncFileListener.ChangeApplier? {
        val workspaceEvents = events.filter { event ->
            event.file?.name?.endsWith(".code-workspace") == true &&
            isInProjectRoot(event.file)
        }

        if (workspaceEvents.isEmpty()) {
            return null
        }

        return object : AsyncFileListener.ChangeApplier {
            override fun afterVfsChange() {
                workspaceEvents.forEach { event ->
                    event.file?.let { handleWorkspaceFileChange(it) }
                }
            }
        }
    }

    private fun handleWorkspaceFileChange(file: VirtualFile) {
        try {
            // Parse the workspace file
            val fileService = WorkspaceFileService.getInstance()
            val folders = fileService.parseWorkspaceFile(File(file.path))

            // Update settings
            val settingsService = WorkspaceSettingsService.getInstance(project)

            // Clear existing folders and add new ones
            settingsService.clearFolders()
            folders.forEach { settingsService.addFolder(it) }

            // Refresh project view
            ProjectView.getInstance(project).refresh()

            // Show notification
            val notification = NotificationGroupManager.getInstance()
                .getNotificationGroup("Code Workspace")
                .createNotification(
                    "Code Workspace",
                    "Reloaded workspace from ${file.name}",
                    NotificationType.INFORMATION
                )

            notification.notify(project)

        } catch (e: Exception) {
            // Show error notification
            val notification = NotificationGroupManager.getInstance()
                .getNotificationGroup("Code Workspace")
                .createNotification(
                    "Code Workspace Error",
                    "Failed to reload workspace file: ${e.message}",
                    NotificationType.ERROR
                )

            notification.notify(project)
        }
    }

    private fun isInProjectRoot(file: VirtualFile?): Boolean {
        if (file == null) return false

        val basePath = project.basePath ?: return false
        val fileParent = file.parent?.path ?: return false

        return fileParent == basePath
    }
}
