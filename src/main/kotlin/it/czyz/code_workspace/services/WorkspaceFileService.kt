package it.czyz.code_workspace.services

import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.JsonSyntaxException
import com.intellij.openapi.project.Project
import it.czyz.code_workspace.models.WorkspaceFolder
import java.io.File

/**
 * Service for reading and writing .code-workspace files.
 * Provides compatibility with VS Code workspace format.
 */
class WorkspaceFileService {

    private val gson: Gson = GsonBuilder().setPrettyPrinting().create()

    /**
     * VS Code workspace file structure
     */
    data class VSCodeWorkspace(
        val folders: List<VSCodeFolder>,
        val settings: Map<String, Any>? = null
    )

    /**
     * VS Code folder representation
     */
    data class VSCodeFolder(
        val path: String,
        val name: String? = null
    )

    /**
     * Parses a .code-workspace file and returns the list of folders
     * @throws IllegalArgumentException if the file is invalid
     * @throws JsonSyntaxException if the JSON is malformed
     */
    fun parseWorkspaceFile(file: File): List<WorkspaceFolder> {
        if (!file.exists()) {
            throw IllegalArgumentException("Workspace file does not exist: ${file.absolutePath}")
        }

        if (!file.name.endsWith(".code-workspace")) {
            throw IllegalArgumentException("File must have .code-workspace extension: ${file.name}")
        }

        val content = file.readText()
        val workspace = try {
            gson.fromJson(content, VSCodeWorkspace::class.java)
        } catch (e: JsonSyntaxException) {
            throw JsonSyntaxException("Invalid JSON in workspace file: ${e.message}", e)
        }

        // Return empty list if no folders (this is valid for a new workspace)
        if (workspace.folders.isEmpty()) {
            return emptyList()
        }

        return workspace.folders.map { folder ->
            WorkspaceFolder(
                path = folder.path,
                name = folder.name
            )
        }
    }

    /**
     * Exports the workspace folders to a .code-workspace file
     * @param folders List of workspace folders to export
     * @param outputFile Target file to write to
     * @param project Current project (for context)
     */
    fun exportWorkspaceFile(
        folders: List<WorkspaceFolder>,
        outputFile: File,
        project: Project
    ) {
        val vscodeFolders = folders.map { folder ->
            VSCodeFolder(
                path = folder.path,
                name = folder.name
            )
        }

        val workspace = VSCodeWorkspace(
            folders = vscodeFolders,
            settings = emptyMap()
        )

        val json = gson.toJson(workspace)
        outputFile.writeText(json)
    }

    companion object {
        /**
         * Gets a singleton instance of the service
         */
        fun getInstance(): WorkspaceFileService {
            return WorkspaceFileService()
        }
    }
}
