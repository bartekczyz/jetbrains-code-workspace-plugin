package it.czyz.code_workspace.actions

import com.intellij.openapi.actionSystem.ActionUpdateThread
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.fileChooser.FileChooserDescriptorFactory
import com.intellij.openapi.fileChooser.FileChooser
import com.intellij.openapi.project.Project
import com.intellij.ide.projectView.ProjectView
import it.czyz.code_workspace.models.WorkspaceFolder
import it.czyz.code_workspace.services.WorkspaceSettingsService

/**
 * Action to add a folder to the workspace.
 * Opens a file chooser dialog to select a directory.
 */
class AddWorkspaceFolderAction : AnAction("Add Folder to Workspace") {

    override fun getActionUpdateThread(): ActionUpdateThread {
        return ActionUpdateThread.BGT
    }

    override fun actionPerformed(e: AnActionEvent) {
        val project = e.project ?: return

        val descriptor = FileChooserDescriptorFactory.createSingleFolderDescriptor()
        descriptor.title = "Select Folder to Add to Workspace"
        descriptor.description = "Choose a directory to pin in the workspace view"

        FileChooser.chooseFile(descriptor, project, null) { file ->
            val service = WorkspaceSettingsService.getInstance(project)
            val folder = WorkspaceFolder.fromVirtualFile(file, project.basePath ?: "")

            if (!service.hasFolder(folder.path)) {
                service.addFolder(folder)

                // Save to workspace file
                saveToWorkspaceFile(project, service)

                refreshProjectView(project)
            }
        }
    }

    override fun update(e: AnActionEvent) {
        e.presentation.isEnabledAndVisible = e.project != null
    }

    private fun refreshProjectView(project: Project) {
        ProjectView.getInstance(project).refresh()
    }

    private fun saveToWorkspaceFile(project: Project, service: WorkspaceSettingsService) {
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
