package it.czyz.code_workspace.models

import com.intellij.openapi.vfs.VirtualFile
import java.io.File

/**
 * Represents a single folder in the workspace.
 * Supports both absolute and relative paths, similar to VS Code workspaces.
 */
data class WorkspaceFolder(
    var path: String = "",
    var name: String? = null  // Optional custom display name
) {
    /**
     * Determines if the path is relative or absolute
     */
    val isRelative: Boolean
        get() = !File(path).isAbsolute

    /**
     * Converts the path to an absolute path based on the project base directory.
     * Returns null if the path cannot be resolved or doesn't exist.
     */
    fun toAbsolutePath(projectBasePath: String): String? {
        return try {
            if (isRelative) {
                val file = File(projectBasePath, path)
                if (file.exists()) file.canonicalPath else null
            } else {
                val file = File(path)
                if (file.exists()) file.canonicalPath else null
            }
        } catch (e: Exception) {
            // Path resolution failed
            null
        }
    }

    /**
     * Gets the display name for this folder.
     * Uses custom name if provided, otherwise uses the directory name.
     */
    fun getDisplayName(): String {
        return name ?: File(path).name
    }

    companion object {
        /**
         * Creates a WorkspaceFolder from a VirtualFile, attempting to use
         * relative paths when possible.
         */
        fun fromVirtualFile(file: VirtualFile, projectBasePath: String): WorkspaceFolder {
            val filePath = file.path
            val basePath = File(projectBasePath).canonicalPath

            // Try to create a relative path if the file is under the project
            val relativePath = if (filePath.startsWith(basePath)) {
                filePath.substring(basePath.length).trimStart('/', '\\')
            } else {
                filePath
            }

            return WorkspaceFolder(
                path = relativePath,
                name = file.name
            )
        }
    }
}
