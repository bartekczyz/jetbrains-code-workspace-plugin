package it.czyz.code_workspace.ui

import com.intellij.icons.AllIcons
import com.intellij.ui.components.JBLabel
import it.czyz.code_workspace.models.WorkspaceFolder
import java.awt.Component
import javax.swing.JList
import javax.swing.ListCellRenderer

/**
 * Custom cell renderer for displaying workspace folders in the settings list.
 * Shows folder icon and display name.
 */
class WorkspaceFolderListCellRenderer : JBLabel(), ListCellRenderer<WorkspaceFolder> {

    init {
        isOpaque = true
        icon = AllIcons.Nodes.Folder
    }

    override fun getListCellRendererComponent(
        list: JList<out WorkspaceFolder>?,
        value: WorkspaceFolder?,
        index: Int,
        isSelected: Boolean,
        cellHasFocus: Boolean
    ): Component {
        value?.let {
            text = "${it.getDisplayName()} (${it.path})"
        }

        if (isSelected) {
            background = list?.selectionBackground
            foreground = list?.selectionForeground
        } else {
            background = list?.background
            foreground = list?.foreground
        }

        return this
    }
}
