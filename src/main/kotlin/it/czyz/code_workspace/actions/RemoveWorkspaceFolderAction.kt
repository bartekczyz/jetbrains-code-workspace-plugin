package it.czyz.code_workspace.actions

import com.intellij.ide.projectView.ProjectView
import com.intellij.openapi.actionSystem.ActionUpdateThread
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.actionSystem.CommonDataKeys
import com.intellij.openapi.project.Project
import it.czyz.code_workspace.services.WorkspaceSettingsService
import java.io.File

/**
 * Action to remove a folder from the workspace.
 * Available in the context menu for workspace folders.
 */
class RemoveWorkspaceFolderAction : AnAction("Remove from Workspace") {

    override fun getActionUpdateThread(): ActionUpdateThread {
        return ActionUpdateThread.BGT
    }

    override fun actionPerformed(e: AnActionEvent) {
        val project = e.project ?: return
        val file = e.getData(CommonDataKeys.VIRTUAL_FILE) ?: return

        val service = WorkspaceSettingsService.getInstance(project)
        val projectBasePath = project.basePath ?: ""

        // Try to find matching folder by comparing paths
        val matchingFolder = service.getFolders().find { folder ->
            val absolutePath = folder.toAbsolutePath(projectBasePath)
            absolutePath == file.path || folder.path == file.path
        }

        matchingFolder?.let {
            service.removeFolder(it.path)

            // Save to workspace file
            saveToWorkspaceFile(project, service)

            refreshProjectView(project)
        }
    }

    override fun update(e: AnActionEvent) {
        val project = e.project
        val file = e.getData(CommonDataKeys.VIRTUAL_FILE)

        e.presentation.isVisible = project != null && file != null && file.isDirectory

        if (project != null && file != null) {
            val service = WorkspaceSettingsService.getInstance(project)
            val projectBasePath = project.basePath ?: ""

            // Check if this folder is in the workspace
            val isInWorkspace = service.getFolders().any { folder ->
                val absolutePath = folder.toAbsolutePath(projectBasePath)
                absolutePath == file.path || folder.path == file.path
            }

            e.presentation.isEnabled = isInWorkspace
        }
    }

    private fun refreshProjectView(project: Project) {
        ProjectView.getInstance(project).refresh()
    }

    private fun saveToWorkspaceFile(project: Project, service: WorkspaceSettingsService) {
        try {
            val fileManager = it.czyz.code_workspace.services.WorkspaceFileManager.getInstance()
            val workspaceFile = fileManager.getWorkspaceFile(project)

            workspaceFile?.let { file ->
                val fileService = it.czyz.code_workspace.services.WorkspaceFileService.getInstance()
                fileService.exportWorkspaceFile(service.getFolders(), file, project)
            }
        } catch (e: Exception) {
            // Silently fail - settings are still saved in IDE
        }
    }
}
