# mobile

Kotlin Multiplatform client. Built with Gradle (the only Gradle part of the project).

| Folder        | Content                                                                                 |
|---------------|-----------------------------------------------------------------------------------------|
| `shared/`     | Shared core: networking, models, format validation only (the rules live in the backend) |
| `androidApp/` | Android application, Jetpack Compose                                                    |
| `iosApp/`     | iOS application, SwiftUI                                                                |

The four screens (sign-in, PIN, dashboard, transfer) are made by the UI contractor from the UI package
(`project-docs/ui-package/`). Every element has an identifier from the identifier contract (REQ-061).
Filled from sprint 7.
