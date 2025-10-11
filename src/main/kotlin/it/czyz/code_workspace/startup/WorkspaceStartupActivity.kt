package it.czyz.code_workspace.startup

import com.intellij.ide.projectView.ProjectView
import com.intellij.notification.NotificationGroupManager
import com.intellij.notification.NotificationType
import com.intellij.openapi.project.Project
import com.intellij.openapi.startup.ProjectActivity
import com.intellij.openapi.vfs.VirtualFile
import it.czyz.code_workspace.services.WorkspaceFileService
import it.czyz.code_workspace.services.WorkspaceSettingsService
import java.io.File

/**
 * Startup activity that automatically detects and loads .code-workspace files
 * from the project root directory when the project is opened.
 */
class WorkspaceStartupActivity : ProjectActivity {

    override suspend fun execute(project: Project) {
        // Find .code-workspace files in the project root
        val workspaceFiles = findWorkspaceFiles(project)

        val workspaceFile = if (workspaceFiles.isEmpty()) {
            // No workspace file exists - create one
            val fileManager = it.czyz.code_workspace.services.WorkspaceFileManager.getInstance()
            fileManager.ensureWorkspaceFileExists(project) ?: return
        } else {
            // Use the first workspace file found
            workspaceFiles.first()
        }

        try {
            // Load the workspace file
            val fileService = WorkspaceFileService.getInstance()
            val folders = fileService.parseWorkspaceFile(workspaceFile)

            // Empty workspace is valid - just silently return
            if (folders.isEmpty()) {
                return
            }

            // Get the settings service
            val settingsService = WorkspaceSettingsService.getInstance(project)

            // Check if workspace is already loaded (avoid reloading on every startup)
            val existingFolders = settingsService.getFolders()
            val newFolders = folders.filter { newFolder ->
                !existingFolders.any { it.path == newFolder.path }
            }

            if (newFolders.isEmpty()) {
                // Workspace already loaded - no notification needed
                return
            }

            // Add new folders to the workspace
            newFolders.forEach { folder ->
                settingsService.addFolder(folder)
            }

            // Refresh the project view
            ProjectView.getInstance(project).refresh()

            // Show notification only when folders are actually loaded
            val notification = NotificationGroupManager.getInstance()
                .getNotificationGroup("Code Workspace")
                .createNotification(
                    "Code Workspace",
                    "Loaded ${newFolders.size} folder(s) from ${workspaceFile.name}",
                    NotificationType.INFORMATION
                )

            notification.notify(project)

        } catch (e: Exception) {
            // Show error notification
            val notification = NotificationGroupManager.getInstance()
                .getNotificationGroup("Code Workspace")
                .createNotification(
                    "Code Workspace Error",
                    "Failed to load workspace file: ${e.message}",
                    NotificationType.ERROR
                )

            notification.notify(project)
        }
    }

    /**
     * Finds all .code-workspace files in the project root directory
     */
    private fun findWorkspaceFiles(project: Project): List<File> {
        val basePath = project.basePath ?: return emptyList()
        val baseDir = File(basePath)

        if (!baseDir.exists() || !baseDir.isDirectory) {
            return emptyList()
        }

        return baseDir.listFiles { file ->
            file.isFile && file.name.endsWith(".code-workspace")
        }?.toList() ?: emptyList()
    }
}
