# Code Workspace Plugin for JetBrains IDEs

<!-- Plugin description -->

A JetBrains IDE plugin that brings Visual Studio Code's workspace functionality to IntelliJ IDEA, WebStorm, PHPStorm, PyCharm, and other JetBrains IDEs.

## Features

- **🚀 Auto-Detection**: Automatically loads `.code-workspace` files from project root on startup
- **📁 Pin Multiple Directories**: Add any directory to your workspace view, even outside your project
- **📄 VS Code Compatible**: Import and export `.code-workspace` files
- **⚙️ Settings Panel**: Manage workspace folders through an intuitive UI
- **🌳 Custom Tree View**: Dedicated "Workspace" tab in the Project tool window
- **🔄 Context Menu Integration**: Right-click folders to add/remove from workspace
- **💾 Persistent**: Workspace configuration saved between IDE sessions
- **🔁 Live Reload**: Automatically reloads when `.code-workspace` file changes

<!-- Plugin description end -->

## Installation

### From Source

1. Clone this repository
2. Run `./gradlew buildPlugin`
3. Install the plugin from `build/distributions/Code_workspace-1.0-SNAPSHOT.zip`

### From JetBrains Marketplace

*(Coming soon)*

## Usage

### Automatic Workspace Detection

The plugin automatically detects and loads `.code-workspace` files placed in your project root directory.

1. Place a `.code-workspace` file in your project root
2. Open or reload your project
3. The workspace folders will be automatically loaded
4. You'll see a notification confirming the import

**Example workspace file:**
```json
{
  "folders": [
    {"path": "src/main/kotlin", "name": "Sources"},
    {"path": "../shared-library", "name": "Shared Lib"}
  ]
}
```

The plugin will also watch for changes to workspace files and automatically reload them!

### Adding Folders to Workspace

**Method 1: Toolbar Action**
- Click the "Code Workspace" menu in the toolbar
- Select "Add Folder to Workspace"
- Choose a directory

**Method 2: Context Menu**
- Right-click any folder in the Project view
- Select "Add to Workspace"

**Method 3: Settings Panel**
- Go to Settings → Project → Code Workspace
- Use the `+` button to add folders

### Viewing Workspace Folders

1. Open the Project tool window
2. Switch to the "Workspace" view tab
3. All pinned folders will be displayed as root nodes

### Importing VS Code Workspaces

1. Click "Code Workspace" → "Import .code-workspace File"
2. Select a `.code-workspace` file
3. Folders will be added to your workspace

### Exporting Workspaces

1. Click "Code Workspace" → "Export to .code-workspace File"
2. Choose a location to save
3. Share the file with team members or use in VS Code

## Project Structure

```
src/main/kotlin/it/czyz/code_workspace/
├── models/              # Data models
│   ├── WorkspaceConfig.kt
│   └── WorkspaceFolder.kt
├── services/            # Business logic
│   ├── WorkspaceSettingsService.kt
│   └── WorkspaceFileService.kt
├── ui/                  # Settings interface
│   ├── WorkspaceSettingsConfigurable.kt
│   ├── WorkspaceSettingsPanel.kt
│   └── WorkspaceFolderListCellRenderer.kt
├── view/                # Project tree integration
│   ├── WorkspaceProjectViewPane.kt
│   ├── WorkspaceRootNode.kt
│   └── WorkspaceTreeStructureProvider.kt
└── actions/             # User actions
    ├── AddWorkspaceFolderAction.kt
    ├── RemoveWorkspaceFolderAction.kt
    ├── ImportWorkspaceAction.kt
    └── ExportWorkspaceAction.kt
```

## Technical Details

### Key Technologies

- **Language**: Kotlin 2.1.0
- **JVM Target**: Java 21
- **Build System**: Gradle with Kotlin DSL
- **IntelliJ Platform**: 2025.1+
- **JSON Parsing**: Gson 2.10.1

### Extension Points Used

- `projectService` - Persistent state management
- `projectConfigurable` - Settings UI integration
- `projectViewPane` - Custom tree view
- `treeStructureProvider` - Tree modification (optional)

### State Persistence

Workspace configuration is persisted to `.idea/codeWorkspace.xml` using IntelliJ Platform's `PersistentStateComponent`.

## Development

### Building

```bash
./gradlew build
```

### Running in Development

```bash
./gradlew runIde
```

### Verification

```bash
./gradlew verifyPlugin
```

### Testing

```bash
./gradlew test
```

## VS Code Workspace Format

The plugin supports the standard VS Code workspace format:

```json
{
  "folders": [
    {
      "path": "relative/or/absolute/path",
      "name": "Optional Custom Name"
    }
  ],
  "settings": {}
}
```

## Compatibility

- **Minimum IDE Version**: 2025.1 (build 251)
- **Compatible IDEs**:
  - IntelliJ IDEA (Community & Ultimate)
  - WebStorm
  - PHPStorm
  - PyCharm (Community & Professional)
  - Rider
  - CLion
  - GoLand
  - RubyMine
  - Android Studio

## Contributing

Contributions are welcome! Please feel free to submit issues and pull requests.

## License

[Add your license here]

## Author

Bartłomiej Czyz

## Acknowledgments

- Inspired by [Visual Studio Code's workspace feature](https://code.visualstudio.com/docs/editor/workspaces)
- Built with the [IntelliJ Platform SDK](https://plugins.jetbrains.com/docs/intellij/)

---

**Note**: This plugin is designed to be compatible with VS Code workspaces, but some advanced VS Code workspace features (like per-folder settings) are not yet implemented.
