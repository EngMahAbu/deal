# AGENTS.md — How AI agents work on the DEAL Android app

> Status: **v1.0, agreed with the owner on 2026-10-26.**
> This file lives at the repo root. `CLAUDE.md` contains only `@AGENTS.md` so every tool reads the same rules.
> Owner: Devops Salamtak. When this file and a direct instruction from the owner disagree, the owner wins; then update this file.

## 1. What we are building

Native Android app for DEAL (ديل), a real-estate resale platform (web: https://aqarnew-1.ai.studio). Arabic-first, RTL, with English as second language. iOS is built separately by another developer and is out of scope.

Source of truth, in priority order:
All docs sit at the repo root.
1. `05_api_confirmed_from_swagger.md` and `swagger.json` (API, confirmed). These **override** doc 04 where they differ.
2. `01_design_system.md`, `02_ui_components_catalog.md` (look and feel).
3. `03_features_and_navigation.md` (screens, routes).
4. `00_platform_overview.md`, `04_api_contracts_and_domain_mapping.md`, `ai_android_implementation_plan.md` (background; 04 was reverse-engineered and contains guesses).

Working maps of the code (keep them current when you add screens, routes or folders): `07_app_structure.md` (screens and how navigation connects them) and `08_project_structure.md` (files and folders, and what goes where). `06_milestones.md` holds the slice plan.

If the docs and the live API disagree, the live API wins: note the difference in the PR and update doc 05.

## 2. Tech stack (fixed unless the owner changes it)

| Concern | Choice |
|---|---|
| Language | Kotlin only (no Java) |
| UI | Jetpack Compose + Material 3. No XML layouts, no Fragments |
| Architecture | **MVI** on top of Clean layers (ui / domain / data). See section 4 |
| DI | Hilt |
| Async | Coroutines + Flow (`StateFlow` for UI state). No RxJava, no LiveData |
| Network | Retrofit + OkHttp + **kotlinx.serialization** (not Moshi/Gson) |
| Navigation | Navigation Compose with **type-safe routes** (`@Serializable` route objects) |
| Images | Coil 3 |
| Local storage | DataStore (prefs); tokens encrypted (Tink-backed). Room only where offline data is needed (e.g. favourites cache) |
| Build | Gradle 9 + AGP 9 (built-in Kotlin support, so no separate `kotlin-android` plugin), Kotlin DSL, version catalog `gradle/libs.versions.toml` |
| SDK | minSdk 26, targetSdk 36, compileSdk 37 (`release(37)`, minor API level 2; set in `app/build.gradle.kts`). Raising targetSdk changes runtime behavior: ask the owner first |
| Package | `com.korashigroup.deal` (namespace and applicationId) |
| Firebase | **Not used for now.** Do not add any Firebase dependency. If a feature needs it (push, crash reporting), stop and ask the owner, who will set up the project together with the agent |
| Formatting | Spotless + ktlint (`android_studio` style, rules in `.editorconfig`) |

Adding any new library: allowed only via the version catalog, and the PR must say why. Never add a library that duplicates one above.

## 3. Project structure

Start as a **single `:app` module, packaged by feature**. Split into Gradle modules only when build time or team size calls for it, and only with owner approval.

```
com.korashigroup.deal
├── core/
│   ├── designsystem/   Theme.kt, Color.kt, Type.kt, Spacing, shared components (DealButton, DealChip, ...)
│   ├── network/        Retrofit setup, AuthInterceptor, token refresh Authenticator, ApiResult, error mapping
│   ├── data/           DataStore, token storage, shared repositories used by several features (lookups/ holds lookups + locations)
│   ├── model/          shared domain models (Money, LocalizedText, Paged<T>, Lookups)
│   ├── ui/             MVI base (MviViewModel, CollectEffects)
│   └── util/
├── feature/
│   ├── auth/           ui/  domain/  data/
│   ├── units/          (browse, search, detail, similar)
│   ├── offers/
│   ├── sell/
│   ├── favorites/
│   ├── inquiries/
│   ├── notifications/
│   └── profile/
└── navigation/         DealNavHost, routes, bottom bar
```

Inside each feature:
- `data/` — `XxxApi` (Retrofit), `XxxDto` (`@Serializable`, mirrors Swagger names exactly), `XxxRepositoryImpl`, DTO→domain mappers.
- `domain/` — domain models, `XxxRepository` interface, use cases **only when they hold logic** (no pass-through use cases).
- `ui/` — `XxxContract.kt` (`XxxState`, `XxxIntent`, `XxxEffect`), `XxxViewModel`, `XxxScreen` (stateful, collects state and effects), `XxxContent` (stateless, previewable).

Data that several features read (lookups, locations, later the current user) does not belong to one feature. It lives in `core/data/<name>/` (Api, Dto, mappers, repository interface and impl, Hilt module), with its domain models in `core/model/`. A feature that only displays it (such as the lookups debug screen) keeps just its `ui/` package. Full map: `08_project_structure.md`.

Dependency rule: `ui → domain ← data`. Domain has no Android, Retrofit or serialization imports. DTOs never reach the UI.

## 4. Code conventions

- Formatting: **Spotless + ktlint**. `./gradlew spotlessApply` fixes formatting, `./gradlew spotlessCheck` verifies it. Android Lint must also pass (`./gradlew lint`) before a PR.

### MVI contract (every screen)
- `XxxState`: one immutable data class holding everything the screen renders (loading flags, content, error). No mutable collections.
- `XxxIntent`: sealed interface of everything the user (or the screen lifecycle) can do, e.g. `Refresh`, `QueryChanged(text)`, `UnitClicked(id)`.
- `XxxEffect`: sealed interface of one-off events the UI must handle once: navigation, snackbar, opening the dialer/WhatsApp.
- The ViewModel exposes `val state: StateFlow<XxxState>`, `val effects: Flow<XxxEffect>` (backed by a `Channel`), and a single entry point `fun onIntent(intent: XxxIntent)`.
- State changes happen only inside the ViewModel via `_state.update { it.copy(...) }` (a pure reduce step). Side work (repository calls) runs in `viewModelScope` and ends with a state update or an effect.
- Composables never call the repository, never hold business state, and send all user actions as intents. `XxxContent(state, onIntent)` is stateless and previewable.
- A shared `MviViewModel<S, I, E>` base class in `core/` may hold the boilerplate, kept small.

### Data layer
- Repositories return **`ApiResult<T>`** (sealed: `Success(data)`, `Failure(error: DataError)`), defined in `core/network`. They never throw to the ViewModel.
- `DataError` is a small sealed type: `Network`, `Unauthorized`, `NotFound`, `Validation(fieldErrors)`, `Server(code)`, `Unknown`. Map HTTP and IO exceptions to it in one place.
- Composables: every reusable component and every `XxxContent` has `@Preview`s in **both LTR and RTL**, light and dark.
- No hard-coded user-facing strings. All in `strings.xml`. Default `values/` = **Arabic**, `values-en/` = English.
- RTL: use `start`/`end`, never `left`/`right`. Mirror directional icons (`autoMirror = true`). Numbers and prices match the website in both languages: Latin digits with comma grouping (`1,200,000`), formatted only with `core/util/formatNumber`, never `String.format` or the app locale. Test every screen in RTL.
- Colors, type, spacing, radii only from `core/designsystem` tokens (from doc 01). No raw hex or dp literals in feature code beyond trivial cases.
- Backend enums are bare integers. Model them as Kotlin enums with an explicit `code: Int` and an `UNKNOWN` fallback; never crash on an unknown value.
- For offers, render buttons and amount limits from the server's `actions`, `nextMin/nextMax`, `step`. Do not re-implement negotiation rules on the client.
- Keep files small and focused; no god-classes. Comments explain *why*, not *what*.

## 5. Testing

| Layer | Required | Tools |
|---|---|---|
| ViewModels | Yes, every new ViewModel: send intents, assert states and effects | JUnit 4, MockK, Turbine, kotlinx-coroutines-test |
| Mappers / use cases / repositories | Yes | JUnit, MockK, MockWebServer for API parsing (use real JSON fixtures in `src/test/resources`) |
| Composables | Key screens only | Compose UI test (`createComposeRule`), Robolectric where practical |
| End-to-end on device | Not required in v1 | — |

**Owner decision, 2026-10-27:** until the owner says otherwise, slices skip writing new tests to save time. Each slice instead adds a row to `09_testing_gaps.md` saying what to test and how. The rules below still apply to the tests that exist.

Rules:
- `./gradlew testDebugUnitTest` must pass before any PR. Never skip, disable or `@Ignore` a test to get green.
- A bug fix comes with a test that fails without the fix.
- Tests never call the real backend. Capture JSON from Swagger examples or (read-only) live responses into fixtures, with personal data removed.

## 6. Using the API

- Base URL: `https://forsa-h3bmgghpcybshtfg.westus3-01.azurewebsites.net/`, all app paths under `/api/`. Set via `BuildConfig.API_BASE_URL` per build type so a staging URL can be added later without code changes.
- Auth: `Authorization: Bearer <accessToken>`; refresh via `POST /api/auth/refresh` in an OkHttp `Authenticator` (single-flight, so concurrent 401s refresh once). On refresh failure, clear session and route to login.
- Send `Accept-Language: ar` or `en` from the current app locale.
- `/api/admin/*` is the staff dashboard: **never call it from the app**.
- There is currently **only production** and one test account.
  - **Read-only calls** (GET units, lookups, locations, `/auth/me`, my offers/favourites/notifications) are allowed freely during development.
  - **Any write is forbidden without the owner's explicit approval in the thread**: offers (create/raise/counter/accept/reject/withdraw), sell requests, uploads, inquiries, profile updates, favourites changes, register/OTP (sends real SMS), password reset. Real sellers and staff see these.
  - Logging in with the test account is allowed.
- Open backend gaps (do not invent solutions, flag them): enum names, FCM device-registration endpoint, no realtime channel (poll / refresh on notification), undeclared error schema (assume ProblemDetails until confirmed).

## 7. Secrets and personal data

- **Never commit secrets**: test-account credentials, API keys, keystores, `google-services.json`, signing configs. They live in `local.properties` (git-ignored), read via `BuildConfig`/Gradle.
- Never write credentials into code, tests, fixtures, docs, commit messages, PR text or agent memory.
- Never log tokens, passwords, OTPs or phone numbers. HTTP body logging only in debug builds, with `Authorization` redacted.
- Before every commit, check the diff for secrets. If one was committed, stop and tell the owner (rotation is needed; rewriting history is not enough).

## 8. Git workflow

The repo is on GitHub (`origin` = https://github.com/EngMahAbu/deal), cloned at `E:\Hijazy\deal` on the owner's PC. **Agents never push and never add or change remotes.** The owner pushes all branches, opens the pull requests and merges them.

### Long-lived branches
| Branch | Holds | Receives merges from |
|---|---|---|
| `main` | Released code only. Every commit on it is a shipped version, tagged `vX.Y.Z` | `release` and `hotfix/*`, by the owner |
| `release` | The version being stabilized for shipping (QA, version bump, last fixes) | `development`, plus `fix/*` branches made from `release` |
| `development` | Integration branch, always buildable. **Default base for all new work** | `feature/*`, `fix/*`, `chore/*` (squash merges) |

**No direct commits** to `main`, `release` or `development`; only the owner's merge commits land there.

### Short-lived branches
- One branch per task, created from `development`: `feature/<short-slug>`, `fix/<short-slug>`, `chore/<short-slug>` (agents in cloud sessions may use the branch name they are given).
- A bug found while stabilizing a release: `fix/<slug>` from `release`, merged back into `release`.
- An urgent fix to a shipped version: `hotfix/<slug>` from `main`, merged into `main` (and tagged), then into `development`.
- **Never delete a branch** after it is merged; branches are kept for history.

### Merging (owner only)
- Task branch into `development` or `release`: **squash merge** (`git merge --squash <branch>`, then one Conventional Commit).
- `development` into `release`, `release` into `main`, `hotfix/*` into `main`, and `release`/`main` back into `development`: **regular merge** (`git merge --no-ff`), never squash, so the branches keep a shared history and don't conflict on the next release.
- After a release reaches `main`: tag it (`git tag v1.0.0`) and merge `main` back into `development`.

### Commits and reviews
- Small changes: one feature slice or one concern, aim for under ~400 changed lines excluding generated files.
- Commits: **Conventional Commits** (`feat(units): add search filters`, `fix(auth): refresh token race`). Imperative, English.
- Never add AI or agent attribution to commit messages (no `Co-Authored-By:` trailer naming an agent or AI tool, no "generated by" lines).
- The agent commits on its task branch locally (hooks must pass) and posts a summary in the project thread with the branch name: what and why, screenshots LTR + RTL for UI, how it was tested (including the local check results), API differences found, open questions.
- **Every slice comes with a ready PR title and PR description** in that summary, so the owner can paste them into GitHub as is. The title is the Conventional Commit line the squash merge should use. The description covers: what changed and why, how it was tested (commands and results), screenshots for UI, API differences, and open questions.
- **One slice at a time: after handing over a slice, the agent stops and waits** until the owner has reviewed and merged it into `development`. Only then does it start the next slice, on a new branch from the updated `development`. It does not stack the next slice on an unmerged branch or start it in parallel, unless the owner says so in the thread.
- The owner pushes the branch, opens the GitHub pull request into `development` (or `release` for release fixes), and **squash-merges it on GitHub, without deleting the branch.**
- Agents never merge their own work, never force-push, never rewrite history on a shared branch.
- There is no CI (GitHub Actions is not used). The agent runs the checks locally (sections 9 and 10) and reports the results in its summary.

## 9. Git hooks (enforced for humans and agents)

The hooks live in `.githooks/` and are activated automatically: every Gradle sync or build runs `git config core.hooksPath .githooks` (see the root `build.gradle.kts`). Android Studio's commit dialog runs them too.

| Hook | What it checks | Fails when |
|---|---|---|
| `pre-commit` | Blocks secret files (`local.properties`, `google-services.json`, keystores, `.env`). If any `.kt`, `.kts`, `.xml` or `.toml` file is staged, runs `./gradlew spotlessCheck` then `./gradlew testDebugUnitTest` | A secret file is staged, formatting is wrong (fix with `./gradlew spotlessApply` and stage again), or a unit test fails |
| `commit-msg` | Conventional Commits format; no AI/agent co-author lines | Message does not look like `type(scope): summary` (merge, revert, fixup and squash messages are allowed), or contains a `Co-authored-by` trailer naming Claude, an AI or an agent |

Rules:
- **Agents never bypass hooks** (`--no-verify` is forbidden). Only the owner may bypass, in an emergency, and says so in the commit summary.
- Exception (owner, 2026-11-19): on website-sync branches (`feature/website-sync`), agents commit with `--no-verify`, and only after the owner has verified the change. They still check `git status` for secret files and write Conventional Commit messages without AI attribution, since the hooks no longer check either.
- The checks run on the working tree, so stage everything you intend to commit, or stash the rest.
- Do not edit or disable hooks without the owner's approval.

## 10. How an agent takes on a task

1. Read this file and the relevant docs section. Check the issue/task scope.
2. If the task is ambiguous, pick the most likely reading, state it in the PR, and proceed (if it is reversible).
3. Work in vertical slices: data → domain → ViewModel (+ tests) → UI (+ previews) → navigation wiring.
4. Build and test locally: `./gradlew spotlessApply lint testDebugUnitTest assembleDebug`.
5. Commit on the task branch (never push) and post the summary in the project thread with the PR title and description (section 8); address review comments on the same branch.
6. Stop. Wait for the owner to review and merge the slice before starting the next one (section 8).
7. Update docs (05, this file) when you learn something that a future agent would otherwise have to rediscover.

## 11. When to stop and ask the owner

Ask **before**:
- any write call to the production API (section 6);
- adding a new library or changing the stack, module structure, minSdk, applicationId or package name;
- changing the design system tokens or deviating from the website's design;
- anything involving signing, Play Console, Firebase, or releases;
- deleting files or features you did not create in the same task;
- work that goes beyond the task's scope (propose it instead).

Do **not** ask, just do and report: implementation choices inside the agreed architecture, refactors within the task, test additions, doc fixes.

## 12. Build order (v1)

1. Project setup: version catalog, Hilt, Spotless/ktlint, git hooks, `core/designsystem` (theme from doc 01, RTL previews), `core/network` (Retrofit, auth, refresh, error mapping).
2. Lookups & locations, units list/search/detail (read-only, can be fully tested against prod).
3. Auth (login with test account; register/OTP flows built, but exercised only with approval).
4. Favourites, notifications (read), profile.
5. Offers (read, then writes with approval), sell requests, inquiries.
6. Firebase only if the owner decides it is needed (push needs a backend device-registration endpoint first).
