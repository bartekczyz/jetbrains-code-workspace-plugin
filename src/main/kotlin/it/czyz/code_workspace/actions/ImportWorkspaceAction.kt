package it.czyz.code_workspace.actions

import com.intellij.ide.projectView.ProjectView
import com.intellij.openapi.actionSystem.ActionUpdateThread
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.fileChooser.FileChooserDescriptorFactory
import com.intellij.openapi.fileChooser.FileChooser
import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.Messages
import it.czyz.code_workspace.services.WorkspaceFileService
import it.czyz.code_workspace.services.WorkspaceSettingsService
import java.io.File

/**
 * Action to import folders from a .code-workspace file.
 * Opens a file chooser to select the workspace file.
 */
class ImportWorkspaceAction : AnAction("Import .code-workspace File") {

    override fun getActionUpdateThread(): ActionUpdateThread {
        return ActionUpdateThread.BGT
    }

    override fun actionPerformed(e: AnActionEvent) {
        val project = e.project ?: return

        val descriptor = FileChooserDescriptorFactory.createSingleFileDescriptor("code-workspace")
        descriptor.title = "Select .code-workspace File to Import"
        descriptor.description = "Choose a VS Code workspace file to import folders from"

        FileChooser.chooseFile(descriptor, project, null) { file ->
            try {
                val fileService = WorkspaceFileService.getInstance()
                val folders = fileService.parseWorkspaceFile(File(file.path))

                val service = WorkspaceSettingsService.getInstance(project)
                var addedCount = 0

                folders.forEach { folder ->
                    if (!service.hasFolder(folder.path)) {
                        service.addFolder(folder)
                        addedCount++
                    }
                }

                Messages.showInfoMessage(
                    project,
                    "Imported $addedCount folder(s) from workspace file\n" +
                            "(${folders.size - addedCount} duplicate(s) skipped)",
                    "Import Successful"
                )

                if (addedCount > 0) {
                    refreshProjectView(project)
                }
            } catch (ex: Exception) {
                Messages.showErrorDialog(
                    project,
                    "Failed to import workspace file:\n${ex.message}",
                    "Import Error"
                )
            }
        }
    }

    override fun update(e: AnActionEvent) {
        e.presentation.isEnabledAndVisible = e.project != null
    }

    private fun refreshProjectView(project: Project) {
        ProjectView.getInstance(project).refresh()
    }
}
