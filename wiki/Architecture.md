# Architecture

## Overview

The apps share as much Kotlin code as they can. Android, iOS, and desktop share both their logic and their screens. The web app shares only the logic, and has its own screens in React.

```mermaid
flowchart BT
  logic["sharedLogic: Kotlin logic"] --> ui["sharedUI: Compose screens"]
  ui --> android["androidApp"]
  ui --> ios["iosApp"]
  ui --> desktop["desktopApp"]
  logic -- JavaScript library --> web["webApp: React screens"]
```

- **`sharedLogic`:** code with no user interface, built for Android, iOS, the JVM, and JavaScript.
- **`sharedUI`:** screens in Compose Multiplatform, built for Android, iOS, and the JVM. It includes `sharedLogic`, so the apps depend on this module only.
- **`androidApp`:** the Android app. Its activity shows the shared `App` screen.
- **`iosApp`:** the iOS app, an Xcode project. A build step in Xcode runs Gradle, which turns `sharedUI` into the `SharedUI` framework. SwiftUI then shows the shared `App` screen.
- **`desktopApp`:** the desktop app for macOS, Windows, and Linux. It opens a window with the shared `App` screen.
- **`webApp`:** the web app, in TypeScript and React. Gradle does not build it. It imports the JavaScript library that Gradle makes from `sharedLogic`.

## Platform code

Code in `commonMain` runs everywhere. When it needs something from the platform, it declares an `expect` function, and each platform provides the `actual` one. For example, `getPlatform()` returns the name of the system the app runs on.

| Source set    | Platform                   |
| ------------- | -------------------------- |
| `commonMain`  | All of them                |
| `androidMain` | Android                    |
| `iosMain`     | iOS                        |
| `jvmMain`     | Desktop                    |
| `jsMain`      | Web, in `sharedLogic` only |

## Repository layout

| Path                        | Contents                                           |
| --------------------------- | -------------------------------------------------- |
| `sharedLogic/`              | Shared logic                                       |
| `sharedUI/`                 | Shared screens                                     |
| `androidApp/`               | Android app                                        |
| `iosApp/`                   | iOS app                                            |
| `desktopApp/`               | Desktop app                                        |
| `webApp/`                   | Web app                                            |
| `gradle/libs.versions.toml` | Versions of the Kotlin and Android dependencies    |
| `gradle/build-logic/`       | The `strict-kotlin` plugin for the Kotlin checks   |
| `gradle/wrapper/`           | The Gradle version the project uses                |
| `config/detekt/detekt.yml`  | Configuration of detekt, ktlint, and Compose rules |
| `kotlin-js-store/`          | Lockfile that Gradle keeps for Kotlin/JS           |
| `pnpm-workspace.yaml`       | Settings for pnpm                                  |
| `scripts/`                  | Project scripts                                    |
| `wiki/`                     | Source of this wiki                                |
| `SDD/`                      | Rules for AI coding agents                         |
| `.githooks/`                | Git hooks                                          |
| `.github/`                  | Pull request templates and GitHub workflows        |

## Checks

| When                                          | What runs                                                                     | Configuration                        |
| --------------------------------------------- | ----------------------------------------------------------------------------- | ------------------------------------ |
| Before each commit                            | `pnpm lint`, `pnpm check:types`, and `pnpm test:scripts`                      | `.githooks/pre-commit`               |
| When you start it, and on each push to `main` | The same commands, `pnpm build`, the Kotlin tests, and a build of the iOS app | `.github/workflows/ci.yml`           |
| On each pull request                          | The **Testing** box in its description is ticked                              | `.github/workflows/pull-request.yml` |
| When `wiki/` changes on `main`                | This wiki is published                                                        | `.github/workflows/publish-wiki.yml` |

| Tool              | Checks                                               | Configuration                          |
| ----------------- | ---------------------------------------------------- | -------------------------------------- |
| TypeScript        | Types, with the strictest options                    | `tsconfig.base.json`                   |
| ESLint            | TypeScript, React, and accessibility                 | `eslint.config.ts`                     |
| Prettier          | Formatting                                           | `.prettierrc.json`                     |
| Stylelint         | SCSS                                                 | `.stylelintrc.json`                    |
| detekt and ktlint | Kotlin and Compose, and the format of Kotlin         | `config/detekt/detekt.yml`             |
| Android Lint      | The manifest, resources, and code of the Android app | `androidApp/build.gradle.kts`          |
| Kotlin compiler   | Warnings, which are errors                           | `gradle/build-logic/`                  |
| swift format      | The format of Swift                                  | `.swift-format`                        |
| SwiftLint         | Swift, and unused code in it                         | `.swiftlint.yml`                       |
| Swift compiler    | Warnings, which are errors                           | `iosApp/Configuration/Config.xcconfig` |
| SDD check         | The agent rules, skills, and this wiki               | `scripts/check-sdd.ts`                 |

No check builds the Android and desktop apps yet, and the check before each commit does not run the Kotlin tests, so [run them yourself](Development-Guide#run-the-tests) before you open a pull request.

## Kotlin checks

Gradle reads `settings.gradle.kts` first. That file includes `gradle/build-logic`, so each Kotlin module can apply `strict-kotlin`. The plugin makes compiler warnings fail the build, and it runs detekt with every rule. `config/detekt/detekt.yml` holds the only exceptions.

```mermaid
flowchart TD
  settings["settings.gradle.kts"] --> includeBuild["includeBuild gradle/build-logic"]
  includeBuild --> plugin["strict-kotlin"]
  plugin --> modules["Root project, androidApp, desktopApp, sharedLogic, sharedUI"]
  plugin --> compiler["Kotlin compiler: warnings are errors"]
  plugin --> detekt["detekt, ktlint, and Compose rules"]
  detekt --> detektConfig["config/detekt/detekt.yml"]
  lint["pnpm lint"] --> lintKotlin["lintKotlin"]
  lintKotlin --> detekt
  lint --> androidLint["Android Lint"]
  types["pnpm check:types"] --> compileAll["compileAllKotlin"]
  compileAll --> compiler
```

- `pnpm lint` runs `lintKotlin` in every module that applies the plugin, then Android Lint on `androidApp`.
- `pnpm check:types` runs `compileAllKotlin`, which compiles every Kotlin target with those compiler options.
- `sharedLogic` and `sharedUI` also turn on explicit API mode in their own `build.gradle.kts` files. That setting is outside the plugin.
