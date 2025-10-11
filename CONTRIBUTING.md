# Contributing to Code Workspace Plugin

Thank you for your interest in contributing to the Code Workspace plugin! This document provides guidelines and instructions for contributing.

## Development Setup

### Prerequisites

- IntelliJ IDEA 2025.1 or later
- JDK 21 or later
- Gradle 8.14.3 or later (included via wrapper)

### Getting Started

1. Clone the repository:
   ```bash
   git clone https://github.com/hsz/jetbrains-code-workspace-plugin.git
   cd jetbrains-code-workspace-plugin
   ```

2. Open the project in IntelliJ IDEA

3. Run the plugin in development mode:
   ```bash
   ./gradlew runIde
   ```

## Building and Testing

### Build the plugin

```bash
./gradlew buildPlugin
```

The built plugin will be available in `build/distributions/`.

### Run tests

```bash
./gradlew test
```

### Run code quality checks

```bash
./gradlew qodana
```

### Verify plugin

```bash
./gradlew verifyPlugin
```

## Code Style

- Follow Kotlin coding conventions
- Use 4 spaces for indentation
- Maximum line length: 120 characters
- The project includes an `.editorconfig` file with style settings

## Submitting Changes

1. **Fork the repository** and create a feature branch:
   ```bash
   git checkout -b feature/your-feature-name
   ```

2. **Make your changes** following the code style guidelines

3. **Write tests** for new functionality

4. **Update documentation** if needed (README.md, CHANGELOG.md)

5. **Run tests and quality checks**:
   ```bash
   ./gradlew test verifyPlugin
   ```

6. **Commit your changes** with descriptive commit messages:
   ```bash
   git commit -m "feat: add new feature description"
   ```

   Use conventional commit format:
   - `feat:` for new features
   - `fix:` for bug fixes
   - `docs:` for documentation changes
   - `refactor:` for code refactoring
   - `test:` for test additions/changes
   - `chore:` for maintenance tasks

7. **Push to your fork**:
   ```bash
   git push origin feature/your-feature-name
   ```

8. **Create a Pull Request** from your fork to the main repository

## Pull Request Guidelines

- Provide a clear description of the changes
- Reference any related issues
- Ensure all tests pass
- Update CHANGELOG.md with your changes under the `[Unreleased]` section
- Keep pull requests focused on a single feature or fix

## Reporting Issues

When reporting issues, please include:

- IntelliJ IDEA version
- Plugin version
- Operating system
- Steps to reproduce the issue
- Expected vs. actual behavior
- Any relevant error messages or logs

## Feature Requests

Feature requests are welcome! Please:

- Check if the feature has already been requested
- Provide a clear use case
- Explain why this feature would be useful

## Questions?

If you have questions about contributing, feel free to open an issue for discussion.

## License

By contributing, you agree that your contributions will be licensed under the MIT License.
