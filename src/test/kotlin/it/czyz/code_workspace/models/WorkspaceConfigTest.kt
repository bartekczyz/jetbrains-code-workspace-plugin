package it.czyz.code_workspace.models

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class WorkspaceConfigTest {

    @Test
    fun `test WorkspaceFolder creation`() {
        val folder = WorkspaceFolder("src", "Source Files")

        assertEquals("src", folder.path)
        assertEquals("Source Files", folder.name)
    }

    @Test
    fun `test WorkspaceFolder toAbsolutePath with relative path`() {
        val folder = WorkspaceFolder("src/main", "Main")
        val basePath = "/project/root"

        val absolutePath = folder.toAbsolutePath(basePath)

        assertEquals("/project/root/src/main", absolutePath)
    }

    @Test
    fun `test WorkspaceFolder toAbsolutePath with absolute path`() {
        val folder = WorkspaceFolder("/absolute/path", "Absolute")
        val basePath = "/project/root"

        val absolutePath = folder.toAbsolutePath(basePath)

        assertEquals("/absolute/path", absolutePath)
    }

    @Test
    fun `test WorkspaceConfig with multiple folders`() {
        val folders = listOf(
            WorkspaceFolder("src", "Source"),
            WorkspaceFolder("docs", "Documentation")
        )
        val config = WorkspaceConfig(folders)

        assertEquals(2, config.folders.size)
        assertEquals("src", config.folders[0].path)
        assertEquals("docs", config.folders[1].path)
    }
}
