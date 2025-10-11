package it.czyz.code_workspace.actions

import com.intellij.ide.projectView.ProjectView
import com.intellij.openapi.actionSystem.ActionUpdateThread
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.actionSystem.CommonDataKeys
import com.intellij.openapi.project.Project
import it.czyz.code_workspace.models.WorkspaceFolder
import it.czyz.code_workspace.services.WorkspaceSettingsService

/**
 * Action to add the right-clicked folder to workspace (context menu action).
 * Uses the folder from the context instead of opening a dialog.
 */
class AddWorkspaceFolderFromContextAction : AnAction("Add to Workspace") {

    override fun getActionUpdateThread(): ActionUpdateThread {
        return ActionUpdateThread.BGT
    }

    override fun actionPerformed(e: AnActionEvent) {
        val project = e.project ?: return
        val file = e.getData(CommonDataKeys.VIRTUAL_FILE) ?: return

        if (!file.isDirectory) {
            return
        }

        val service = WorkspaceSettingsService.getInstance(project)
        val folder = WorkspaceFolder.fromVirtualFile(file, project.basePath ?: "")

        if (!service.hasFolder(folder.path)) {
            service.addFolder(folder)

            // Save to workspace file
            saveToWorkspaceFile(project, service)

            refreshProjectView(project)
        }
    }

    override fun update(e: AnActionEvent) {
        val project = e.project
        val file = e.getData(CommonDataKeys.VIRTUAL_FILE)

        e.presentation.isVisible = project != null && file != null && file.isDirectory

        if (project != null && file != null && file.isDirectory) {
            val service = WorkspaceSettingsService.getInstance(project)
            val projectBasePath = project.basePath ?: ""
            val folder = WorkspaceFolder.fromVirtualFile(file, projectBasePath)

            // Show "Add to Workspace" if not already in workspace
            e.presentation.isEnabled = !service.hasFolder(folder.path)
        }
    }

    private fun refreshProjectView(project: Project) {
        ProjectView.getInstance(project).refresh()
    }

    private fun saveToWorkspaceFile(project: Project, service: it.czyz.code_workspace.services.WorkspaceSettingsService) {
        try {
            val fileManager = it.czyz.code_workspace.services.WorkspaceFileManager.getInstance()
            val workspaceFile = fileManager.ensureWorkspaceFileExists(project)

            workspaceFile?.let { file ->
                val fileService = it.czyz.code_workspace.services.WorkspaceFileService.getInstance()
                fileService.exportWorkspaceFile(service.getFolders(), file, project)
            }
        } catch (e: Exception) {
            // Silently fail - settings are still saved in IDE
        }
    }
}
