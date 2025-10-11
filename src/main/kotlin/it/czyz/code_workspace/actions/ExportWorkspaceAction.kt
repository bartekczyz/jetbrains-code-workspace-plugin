package it.czyz.code_workspace.actions

import com.intellij.openapi.actionSystem.ActionUpdateThread
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.fileChooser.FileSaverDescriptor
import com.intellij.openapi.fileChooser.FileChooserFactory
import com.intellij.openapi.ui.Messages
import it.czyz.code_workspace.services.WorkspaceFileService
import it.czyz.code_workspace.services.WorkspaceSettingsService

/**
 * Action to export the current workspace configuration to a .code-workspace file.
 * Opens a file save dialog to choose the destination.
 */
class ExportWorkspaceAction : AnAction("Export to .code-workspace File") {

    override fun getActionUpdateThread(): ActionUpdateThread {
        return ActionUpdateThread.BGT
    }

    override fun actionPerformed(e: AnActionEvent) {
        val project = e.project ?: return

        val service = WorkspaceSettingsService.getInstance(project)
        val folders = service.getFolders()

        if (folders.isEmpty()) {
            Messages.showWarningDialog(
                project,
                "No folders to export. Add folders to the workspace first.",
                "Export Warning"
            )
            return
        }

        val descriptor = FileSaverDescriptor(
            "Export Workspace",
            "Select location to save .code-workspace file",
            "code-workspace"
        )

        val dialog = FileChooserFactory.getInstance()
            .createSaveFileDialog(descriptor, project)

        val projectPath = project.basePath?.let { java.nio.file.Paths.get(it) }
        val fileWrapper = dialog.save(projectPath, "workspace.code-workspace")

        fileWrapper?.let { wrapper ->
            try {
                val fileService = WorkspaceFileService.getInstance()
                val outputFile = java.io.File(wrapper.file.path)
                fileService.exportWorkspaceFile(folders, outputFile, project)

                Messages.showInfoMessage(
                    project,
                    "Workspace exported to ${wrapper.file.name}\n" +
                            "Exported ${folders.size} folder(s)",
                    "Export Successful"
                )
            } catch (ex: Exception) {
                Messages.showErrorDialog(
                    project,
                    "Failed to export workspace file:\n${ex.message}",
                    "Export Error"
                )
            }
        }
    }

    override fun update(e: AnActionEvent) {
        val project = e.project
        e.presentation.isEnabledAndVisible = project != null

        if (project != null) {
            val service = WorkspaceSettingsService.getInstance(project)
            e.presentation.isEnabled = service.getFolders().isNotEmpty()
        }
    }
}
