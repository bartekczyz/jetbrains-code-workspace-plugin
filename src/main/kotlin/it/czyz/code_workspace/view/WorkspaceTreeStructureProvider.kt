package it.czyz.code_workspace.view

import com.intellij.ide.projectView.TreeStructureProvider
import com.intellij.ide.projectView.ViewSettings
import com.intellij.ide.util.treeView.AbstractTreeNode
import com.intellij.openapi.project.Project

/**
 * Optional tree structure provider for modifying the standard project view.
 * Can be used to add workspace indicators or custom groupings.
 */
class WorkspaceTreeStructureProvider(private val project: Project) : TreeStructureProvider {

    override fun modify(
        parent: AbstractTreeNode<*>,
        children: Collection<AbstractTreeNode<*>>,
        settings: ViewSettings
    ): Collection<AbstractTreeNode<*>> {
        // Currently passes through unchanged
        // Can be extended to add workspace-specific modifications to the default project view
        return children
    }
}
