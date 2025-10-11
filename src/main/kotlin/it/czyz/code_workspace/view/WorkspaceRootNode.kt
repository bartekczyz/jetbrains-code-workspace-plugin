package it.czyz.code_workspace.view

import com.intellij.icons.AllIcons
import com.intellij.ide.projectView.PresentationData
import com.intellij.ide.projectView.ViewSettings
import com.intellij.ide.projectView.impl.nodes.PsiDirectoryNode
import com.intellij.ide.util.treeView.AbstractTreeNode
import com.intellij.openapi.project.Project
import com.intellij.openapi.vfs.LocalFileSystem
import com.intellij.psi.PsiDirectory
import com.intellij.psi.PsiManager
import it.czyz.code_workspace.services.WorkspaceSettingsService

/**
 * Root node for the workspace tree view.
 * Contains all pinned workspace folders.
 */
class WorkspaceRootNode(
    project: Project,
    private val viewSettings: ViewSettings
) : AbstractTreeNode<Project>(project, project) {

    override fun getChildren(): Collection<AbstractTreeNode<*>> {
        val project = myProject ?: return emptyList()
        val service = WorkspaceSettingsService.getInstance(project)
        val psiManager = PsiManager.getInstance(project)
        val projectBasePath = project.basePath ?: return emptyList()

        return service.getFolders().mapNotNull { folder ->
            val absolutePath = folder.toAbsolutePath(projectBasePath)

            absolutePath?.let { path ->
                val virtualFile = LocalFileSystem.getInstance().findFileByPath(path)

                virtualFile?.let { file ->
                    if (file.isDirectory) {
                        val psiDirectory = psiManager.findDirectory(file)
                        psiDirectory?.let {
                            WorkspaceFolderNode(project, it, viewSettings, folder.name)
                        }
                    } else null
                }
            }
        }
    }

    override fun update(presentation: PresentationData) {
        presentation.presentableText = "Workspace Folders"
        presentation.setIcon(AllIcons.Nodes.Folder)
    }
}

/**
 * Node representing a single workspace folder in the tree.
 * Extends PsiDirectoryNode to get standard directory behavior.
 */
class WorkspaceFolderNode(
    project: Project,
    value: PsiDirectory,
    viewSettings: ViewSettings,
    private val customName: String? = null
) : PsiDirectoryNode(project, value, viewSettings) {

    override fun update(data: PresentationData) {
        super.update(data)

        // Use custom name if provided
        customName?.let {
            data.presentableText = it
        }

        // Add folder icon
        data.setIcon(AllIcons.Nodes.Folder)
    }

    override fun getTypeSortWeight(sortByType: Boolean): Int {
        // Keep workspace folders at the top
        return -1
    }

    override fun getSortKey(): Comparable<*>? {
        // Use custom name for sorting if available
        return customName ?: super.getSortKey()
    }
}
