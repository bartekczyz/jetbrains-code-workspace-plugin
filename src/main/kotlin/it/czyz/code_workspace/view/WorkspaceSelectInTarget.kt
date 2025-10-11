package it.czyz.code_workspace.view

import com.intellij.ide.SelectInContext
import com.intellij.ide.SelectInTarget
import com.intellij.openapi.project.Project
import com.intellij.openapi.vfs.VirtualFile
import com.intellij.openapi.wm.ToolWindowManager
import it.czyz.code_workspace.services.WorkspaceSettingsService

/**
 * SelectInTarget implementation for the Workspace view.
 * Enables "Select In" navigation to select files in the workspace view.
 */
class WorkspaceSelectInTarget(private val pane: WorkspaceProjectViewPane) : SelectInTarget {

    override fun canSelect(context: SelectInContext): Boolean {
        val file = context.virtualFile ?: return false
        val project = context.project ?: return false

        // Check if the file is within any workspace folder
        return isFileInWorkspace(file, project)
    }

    override fun selectIn(context: SelectInContext, requestFocus: Boolean) {
        val project = context.project ?: return
        val file = context.virtualFile ?: return

        // Activate the Project tool window and switch to Workspace tab
        val toolWindowManager = ToolWindowManager.getInstance(project)
        val toolWindow = toolWindowManager.getToolWindow("Project") ?: return

        toolWindow.activate {
            // Select the pane
            val projectView = com.intellij.ide.projectView.ProjectView.getInstance(project)
            projectView.changeView(WorkspaceProjectViewPane.ID)

            // Select the file in the tree
            pane.select(null, file, requestFocus)
        }
    }

    override fun getToolWindowId(): String {
        return "Project"
    }

    override fun getMinorViewId(): String {
        return WorkspaceProjectViewPane.ID
    }

    override fun getWeight(): Float {
        return 5f
    }

    override fun toString(): String {
        return "Workspace"
    }

    /**
     * Check if a file is within any workspace folder.
     */
    private fun isFileInWorkspace(file: VirtualFile, project: Project): Boolean {
        val service = WorkspaceSettingsService.getInstance(project)
        val projectBasePath = project.basePath ?: return false

        return service.getFolders().any { folder ->
            val absolutePath = folder.toAbsolutePath(projectBasePath) ?: return@any false
            file.path.startsWith(absolutePath)
        }
    }
}
