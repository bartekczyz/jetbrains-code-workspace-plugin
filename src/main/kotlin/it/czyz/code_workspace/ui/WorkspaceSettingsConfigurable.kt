package it.czyz.code_workspace.ui

import com.intellij.openapi.options.Configurable
import com.intellij.openapi.project.Project
import javax.swing.JComponent

/**
 * Provides the settings UI for the Code Workspace plugin.
 * Integrates with IntelliJ's Settings dialog.
 */
class WorkspaceSettingsConfigurable(private val project: Project) : Configurable {

    private var settingsPanel: WorkspaceSettingsPanel? = null

    override fun getDisplayName(): String = "Code Workspace"

    override fun createComponent(): JComponent {
        settingsPanel = WorkspaceSettingsPanel(project)
        return settingsPanel!!.getPanel()
    }

    override fun isModified(): Boolean {
        return settingsPanel?.isModified() ?: false
    }

    override fun apply() {
        settingsPanel?.apply()
    }

    override fun reset() {
        settingsPanel?.reset()
    }

    override fun disposeUIResources() {
        settingsPanel = null
    }
}
