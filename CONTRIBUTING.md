# Contributing to ScreenClock

Thank you for your interest in contributing to ScreenClock! This document provides guidelines and information for contributors.

## Code of Conduct

Please be respectful and constructive in all interactions. We welcome contributors of all experience levels.

## Getting Started

### Prerequisites

- Android Studio Hedgehog (2023.1.1) or newer
- JDK 17
- Android SDK with API 35
- An Android device or emulator running Android 8.0+

### Setting Up the Development Environment

1. Fork the repository on GitHub
2. Clone your fork:
   ```bash
   git clone https://github.com/YOUR_USERNAME/ScreenClock.git
   cd ScreenClock
   ```
3. Open the project in Android Studio
4. Sync Gradle and wait for dependencies to download
5. Run the app on a device/emulator to verify setup

## Development Workflow

### Branch Naming

Use descriptive branch names:
- `feature/add-widget` - New features
- `fix/overlay-crash` - Bug fixes
- `docs/update-readme` - Documentation changes
- `refactor/database-layer` - Code refactoring

### Making Changes

1. Create a new branch from `main`:
   ```bash
   git checkout -b feature/your-feature-name
   ```

2. Make your changes following our coding standards

3. Write tests for new functionality

4. Run the test suite:
   ```bash
   ./gradlew test
   ./gradlew connectedAndroidTest
   ```

5. Commit your changes with clear messages:
   ```bash
   git commit -m "Add weekly average calculation to statistics"
   ```

6. Push to your fork:
   ```bash
   git push origin feature/your-feature-name
   ```

7. Open a Pull Request

## Coding Standards

### Kotlin Style

We follow the [Kotlin Coding Conventions](https://kotlinlang.org/docs/coding-conventions.html) with these additions:

- Use meaningful variable names
- Prefer `val` over `var` when possible
- Use data classes for simple data holders
- Use sealed classes for representing restricted hierarchies

### Compose Guidelines

- Use `remember` and `derivedStateOf` appropriately
- Keep composables small and focused
- Use preview annotations for UI development
- Follow Material 3 design guidelines

### Architecture Guidelines

- Follow MVVM pattern
- Keep ViewModels free of Android framework dependencies (except lifecycle)
- Use repositories for data access
- Use Kotlin Flow for reactive streams

### Testing Guidelines

- Write unit tests for all business logic
- Use descriptive test names: `shouldCalculateAverageDuration_whenMultipleSessionsExist`
- Mock dependencies using Mockito
- Aim for high test coverage on repositories and ViewModels

## Pull Request Process

### Before Submitting

- [ ] Code compiles without warnings
- [ ] All tests pass
- [ ] New code has test coverage
- [ ] Code follows our style guidelines
- [ ] Documentation updated if needed

### PR Description

Include in your PR description:
- What changes were made
- Why the changes were made
- How to test the changes
- Screenshots for UI changes

### Review Process

1. A maintainer will review your PR
2. Address any feedback or requested changes
3. Once approved, a maintainer will merge your PR

## Reporting Issues

### Bug Reports

Include:
- Android version
- Device model
- Steps to reproduce
- Expected behavior
- Actual behavior
- Screenshots/logs if applicable

### Feature Requests

Include:
- Clear description of the feature
- Use case / why it's needed
- How it fits with ScreenClock's privacy-first philosophy

## Privacy Considerations

ScreenClock is built on a privacy-first philosophy. When contributing, please ensure:

- No new network permissions are added
- No analytics or tracking is introduced
- No invasive APIs (Usage Stats, Accessibility) are used
- User data stays on-device

Any PR that compromises user privacy will not be accepted.

## Areas for Contribution

### Good First Issues

Look for issues labeled `good-first-issue` for beginner-friendly tasks.

### Help Wanted

- Improving test coverage
- Documentation improvements
- Accessibility enhancements
- Performance optimizations
- UI/UX improvements

### Future Features (v1.1+)

- Hourly breakdown visualization
- Calendar heatmap
- CSV export
- Home screen widget
- Custom day reset time

## Questions?

Feel free to open an issue with the `question` label if you need help or clarification.

---

Thank you for contributing to ScreenClock!
