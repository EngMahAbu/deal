# AI-Assisted Native Android Implementation Plan
**Project:** Aqar Real Estate App (Native Android)
**Core Stack:** Kotlin, Jetpack Compose, MVVM + Clean Architecture, Hilt, Coroutines/Flow

This document outlines the four-phase strategy for building the Aqar Android application using AI. By following this structured approach, we ensure the AI generates high-quality, maintainable, and scalable code.

## Phase 1: Context Extraction & Design System
Before generating feature code, we must establish the foundational UI and data contracts so the AI has strict boundaries to work within.

*   **Compose Theme Generation:** Extract design tokens (colors, typography, spacing) from the website/Figma. The AI will translate these into Jetpack Compose Material 3 files (`Theme.kt`, `Color.kt`, `Type.kt`).
*   **API Contract Translation:** Define the JSON structures from the website's APIs. The AI will use these to generate Kotlin Data Classes (using Moshi or Kotlinx Serialization) and Retrofit `ApiService` interfaces.
*   **Localization & RTL Setup:** Ensure the app is ready for the MENA region. The AI will generate the base `strings.xml` and Arabic `values-ar/strings.xml` files, configuring Compose layouts to support Right-to-Left (RTL) natively.

## Phase 2: Establish Architectural Constraints
To prevent spaghetti code, we will enforce strict architectural rules that the AI must follow in every prompt.

*   **The System Prompt (`architecture_rules.md`):** We will create a rulebook defining the use of Clean Architecture (Presentation, Domain, Data layers) and MVVM. 
*   **Dependency Injection:** The AI will be instructed to use Dagger Hilt for all dependency injections to keep modules decoupled.
*   **Gradle & Build Configuration:** Set up a modern build system. The AI will generate Kotlin DSL (`build.gradle.kts`) scripts and a Version Catalog (`libs.versions.toml`) for centralized dependency management.

## Phase 3: Iterative Prompting Execution
We will build the app feature-by-feature using micro-tasks. The AI will act as a developer completing specific Jira/ClickUp tickets.

*   **Step 3.1 - Data & Domain Layers:** For a given feature (e.g., Property Search), prompt the AI to write the Room DAOs, Retrofit calls, Repository implementations, and Domain `UseCases` returning Kotlin `Result` wrappers.
*   **Step 3.2 - UI Components (Atoms/Molecules):** Prompt the AI to build isolated, stateless Jetpack Compose functions (e.g., `PropertyCard`, `FilterChip`). Every component must include a `@Preview` composable for easy verification.
*   **Step 3.3 - ViewModels & State:** Prompt the AI to create the `ViewModel` bridging the UseCases to the UI. It will use `StateFlow` to expose Unidirectional Data Flow (UDF) states like `Loading`, `Success`, and `Error`.

## Phase 4: Infrastructure & Quality Assurance
AI-generated code requires strict automated checks to catch hallucinations or regressions.

*   **CI/CD Automation:** The AI will write GitHub Actions or Bitrise YAML workflows to run linters (`ktlint`), unit tests, and build the APK on every pull request.
*   **Backend & Analytics Integration:** The AI will generate the boilerplate for Firebase Analytics, Crashlytics, and Firebase Cloud Messaging (FCM) for push notifications.
*   **Automated Testing:** After completing a feature, prompt the AI to write JUnit 5 tests. It will use MockK to mock repositories and Turbine to assert Kotlin `StateFlow` emissions.