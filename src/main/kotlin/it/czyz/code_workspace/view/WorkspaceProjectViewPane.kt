package it.czyz.code_workspace.view

import com.intellij.icons.AllIcons
import com.intellij.ide.SelectInTarget
import com.intellij.ide.projectView.ViewSettings
import com.intellij.ide.projectView.impl.ProjectAbstractTreeStructureBase
import com.intellij.ide.projectView.impl.ProjectViewPane
import com.intellij.ide.projectView.impl.ProjectViewTree
import com.intellij.ide.util.treeView.AbstractTreeNode
import com.intellij.openapi.project.Project
import com.intellij.ui.ScrollPaneFactory
import com.intellij.ui.tree.AsyncTreeModel
import com.intellij.ui.tree.StructureTreeModel
import com.intellij.util.concurrency.Invoker
import javax.swing.Icon
import javax.swing.JComponent
import javax.swing.tree.DefaultTreeModel

/**
 * Custom project view pane that displays workspace folders.
 *
 * This implementation follows the exact pattern used by ProjectViewPane in IntelliJ Platform.
 * It provides full native IDE functionality by properly integrating with the parent class
 * infrastructure, which automatically handles:
 * - Click behavior based on IDE settings (single/double-click)
 * - Keyboard navigation (Enter, arrows, etc.)
 * - Right-click context menus with all standard actions
 * - Drag and drop
 * - Speed search
 * - VCS decorations and colors
 * - File decorators
 * - All other IDE integrations
 *
 * The ONLY difference from the standard Project view is the tree structure:
 * workspace folders appear as root nodes instead of the project root.
 */
class WorkspaceProjectViewPane(project: Project) : ProjectViewPane(project) {

    companion object {
        const val ID = "CodeWorkspace"
        const val TITLE = "Workspace"
    }

    override fun getTitle(): String = TITLE

    override fun getIcon(): Icon = AllIcons.Nodes.Folder

    override fun getId(): String = ID

    override fun getWeight(): Int = 5

    /**
     * Creates the tree structure that defines what nodes appear and how they're organized.
     * This is where we customize the view to show workspace folders as roots.
     */
    override fun createStructure(): ProjectAbstractTreeStructureBase {
        return WorkspaceTreeStructure(myProject)
    }

    override fun getTreeStructure(): ProjectAbstractTreeStructureBase {
        return createStructure()
    }

    override fun createSelectInTarget(): SelectInTarget {
        return WorkspaceSelectInTarget(this)
    }

    /**
     * Custom tree structure for the workspace view.
     * Defines workspace folders as root nodes.
     */
    inner class WorkspaceTreeStructure(
        project: Project
    ) : ProjectAbstractTreeStructureBase(project) {

        override fun getRootElement(): WorkspaceRootNode {
            return WorkspaceRootNode(myProject, createSettings())
        }

        override fun getChildElements(element: Any): Array<Any> {
            return when (element) {
                is AbstractTreeNode<*> -> element.children.toTypedArray()
                else -> emptyArray()
            }
        }

        override fun commit() {
            // No-op
        }

        override fun hasSomethingToCommit(): Boolean {
            return false
        }

        override fun getProviders(): MutableList<com.intellij.ide.projectView.TreeStructureProvider>? {
            // Return registered tree structure providers so they can modify the tree
            return super.getProviders()
        }

        private fun createSettings(): ViewSettings {
            return object : ViewSettings {
                override fun isFoldersAlwaysOnTop(): Boolean = true
                override fun isShowMembers(): Boolean = false
                override fun isStructureView(): Boolean = false
                override fun isShowModules(): Boolean = false
                override fun isFlattenPackages(): Boolean = false
                override fun isAbbreviatePackageNames(): Boolean = false
                override fun isHideEmptyMiddlePackages(): Boolean = true
                override fun isShowLibraryContents(): Boolean = false
            }
        }
    }

    override fun dispose() {
        super.dispose()
    }
}
