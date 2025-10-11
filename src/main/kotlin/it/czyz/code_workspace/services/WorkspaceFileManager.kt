package it.czyz.code_workspace.services

import com.intellij.openapi.project.Project
import java.io.File

/**
 * Manages workspace file creation and lifecycle.
 */
class WorkspaceFileManager {

    /**
     * Ensures a workspace file exists in the project root.
     * Creates one if it doesn't exist.
     * @return The workspace file
     */
    fun ensureWorkspaceFileExists(project: Project): File? {
        val basePath = project.basePath ?: return null
        val baseDir = File(basePath)

        if (!baseDir.exists() || !baseDir.isDirectory) {
            return null
        }

        // Check if any .code-workspace file already exists
        val existingWorkspaceFile = findWorkspaceFile(baseDir)
        if (existingWorkspaceFile != null) {
            return existingWorkspaceFile
        }

        // Create new workspace file
        val projectName = project.name
        val workspaceFile = File(baseDir, "$projectName.code-workspace")

        // Write empty workspace structure
        val emptyWorkspace = """
            {
              "folders": [],
              "settings": {}
            }
        """.trimIndent()

        workspaceFile.writeText(emptyWorkspace)

        return workspaceFile
    }

    /**
     * Finds an existing .code-workspace file in the directory
     */
    fun findWorkspaceFile(directory: File): File? {
        return directory.listFiles { file ->
            file.isFile && file.name.endsWith(".code-workspace")
        }?.firstOrNull()
    }

    /**
     * Gets or creates the workspace file for a project
     */
    fun getWorkspaceFile(project: Project): File? {
        val basePath = project.basePath ?: return null
        val baseDir = File(basePath)

        return findWorkspaceFile(baseDir) ?: ensureWorkspaceFileExists(project)
    }

    companion object {
        fun getInstance(): WorkspaceFileManager {
            return WorkspaceFileManager()
        }
    }
}
