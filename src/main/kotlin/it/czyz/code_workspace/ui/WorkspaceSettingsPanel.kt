package it.czyz.code_workspace.ui

import com.intellij.ide.projectView.ProjectView
import com.intellij.openapi.fileChooser.FileChooserDescriptorFactory
import com.intellij.openapi.fileChooser.FileChooser
import com.intellij.openapi.project.Project
import com.intellij.ui.ToolbarDecorator
import com.intellij.ui.components.JBList
import it.czyz.code_workspace.models.WorkspaceFolder
import it.czyz.code_workspace.services.WorkspaceSettingsService
import java.awt.BorderLayout
import javax.swing.DefaultListModel
import javax.swing.JPanel

/**
 * Settings panel UI for managing workspace folders.
 * Provides add, remove, and reorder functionality.
 */
class WorkspaceSettingsPanel(private val project: Project) {

    private val panel = JPanel(BorderLayout())
    private val listModel = DefaultListModel<WorkspaceFolder>()
    private val folderList = JBList(listModel)
    private val service = WorkspaceSettingsService.getInstance(project)

    init {
        createUI()
        reset()
    }

    private fun createUI() {
        // Configure the list to display folder names
        folderList.cellRenderer = WorkspaceFolderListCellRenderer()

        // Create toolbar with actions
        val decorator = ToolbarDecorator.createDecorator(folderList)
            .setAddAction { addFolder() }
            .setRemoveAction { removeFolder() }
            .setMoveUpAction { moveUp() }
            .setMoveDownAction { moveDown() }
            .createPanel()

        panel.add(decorator, BorderLayout.CENTER)
    }

    /**
     * Opens a folder chooser dialog to add a new workspace folder
     */
    private fun addFolder() {
        val descriptor = FileChooserDescriptorFactory.createSingleFolderDescriptor()
        descriptor.title = "Select Folder to Add to Workspace"
        descriptor.description = "Choose a directory to pin in the workspace view"

        FileChooser.chooseFile(descriptor, project, null) { file ->
            val folder = WorkspaceFolder.fromVirtualFile(
                file,
                project.basePath ?: ""
            )

            // Avoid duplicates
            if (!listModel.elements().toList().any { it.path == folder.path }) {
                listModel.addElement(folder)
            }
        }
    }

    /**
     * Removes the selected folder from the list
     */
    private fun removeFolder() {
        val selectedIndex = folderList.selectedIndex
        if (selectedIndex >= 0) {
            listModel.remove(selectedIndex)
        }
    }

    /**
     * Moves the selected folder up in the list
     */
    private fun moveUp() {
        val index = folderList.selectedIndex
        if (index > 0) {
            val folder = listModel.get(index)
            listModel.remove(index)
            listModel.add(index - 1, folder)
            folderList.selectedIndex = index - 1
        }
    }

    /**
     * Moves the selected folder down in the list
     */
    private fun moveDown() {
        val index = folderList.selectedIndex
        if (index >= 0 && index < listModel.size - 1) {
            val folder = listModel.get(index)
            listModel.remove(index)
            listModel.add(index + 1, folder)
            folderList.selectedIndex = index + 1
        }
    }

    fun getPanel(): JPanel = panel

    /**
     * Checks if the settings have been modified
     */
    fun isModified(): Boolean {
        val currentFolders = service.getFolders()
        val uiFolders = listModel.elements().toList()

        if (currentFolders.size != uiFolders.size) return true

        return currentFolders.zip(uiFolders).any { (current, ui) ->
            current.path != ui.path || current.name != ui.name
        }
    }

    /**
     * Applies the settings from the UI to the service
     */
    fun apply() {
        // Clear existing folders
        service.clearFolders()

        // Add all folders from UI
        listModel.elements().toList().forEach { service.addFolder(it) }

        // Refresh project view to show changes
        ProjectView.getInstance(project).refresh()
    }

    /**
     * Resets the UI to match the current settings
     */
    fun reset() {
        listModel.clear()
        service.getFolders().forEach { listModel.addElement(it) }
    }
}
