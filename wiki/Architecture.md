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

## Where this is going

The project still shows the one screen from its template. As real screens replace it, iOS gets its own screens in SwiftUI, so that it looks and behaves like other iPhone apps. Android and desktop keep sharing theirs.

| App     | Screens                                             | Shared Kotlin        |
| ------- | --------------------------------------------------- | -------------------- |
| Android | Compose with Material 3                             | Logic and ViewModels |
| Desktop | The same components, with layouts for large windows | Logic and ViewModels |
| iOS     | SwiftUI, with a Compose screen only as an exception | Logic and ViewModels |
| Web     | React                                               | Logic only           |

A ViewModel holds the state of a screen. They will be in a module of their own, so the iOS app can use them without the Compose screens.

## Platform code

Code in `commonMain` runs everywhere. When it needs something from the platform, it declares an `expect` function, and each platform provides the `actual` one. For example, `getPlatform()` returns the name of the system the app runs on.

| Source set    | Platform                   |
| ------------- | -------------------------- |
| `commonMain`  | All of them                |
| `androidMain` | Android                    |
| `iosMain`     | iOS                        |
| `jvmMain`     | Desktop                    |
| `jsMain`      | Web, in `sharedLogic` only |

## sharedLogic

`sharedLogic` holds the Kotlin logic that every app uses, with no screens. Most of that code is in `sharedLogic/src/commonMain/`, so it compiles for Android, iOS, the JVM, and JavaScript. When it needs a platform API, `commonMain` declares `expect`, and each platform source set provides `actual`. The platform classes stay private. Callers use `getPlatform()`.

| Source set    | What `getPlatform().name` returns                          |
| ------------- | ---------------------------------------------------------- |
| `androidMain` | `Android` and the SDK version                              |
| `iosMain`     | The iOS system name and version                            |
| `jvmMain`     | `Java` and the JVM version                                 |
| `jsMain`      | The browser name, or `Unknown` if the browser is not known |

```mermaid
flowchart TD
  common["commonMain: Greeting, Dictionary, getPlatform"] --> android["androidMain"]
  common --> ios["iosMain"]
  common --> jvm["jvmMain"]
  common --> js["jsMain"]
  android --> sharedUI["sharedUI"]
  ios --> sharedUI
  jvm --> sharedUI
  sharedUI --> nativeApps["androidApp, iosApp, desktopApp"]
  js --> web["webApp"]
```

`Greeting.greet()` asks `getPlatform()` for the platform name, then asks `getDictionary()` for the hello text. The greeting code is the same on every platform. Only the name changes. All text that users see is in `sharedLogic/src/commonMain/kotlin/org/uyil/thirukkural/i18n/`. Apps call `getDictionary()`. If a language misses a string, the build fails.

Android, iOS, and desktop depend on `sharedUI`, and `sharedUI` depends on `sharedLogic`. The Compose `App` screen calls `getDictionary()` and `Greeting().greet()`. The web app has React screens, so it cannot use `sharedUI`. `pnpm build:shared` compiles `sharedLogic` to a JavaScript library, and `webApp/package.json` links to that library. Only declarations marked `@JsExport` are visible to JavaScript, such as `Greeting`, `getDictionary`, and `getColor`. `Platform` stays a Kotlin API. The web still gets the browser name, because `Greeting.greet()` uses it internally.

To see what the web app can import, run `pnpm build:shared` and read `sharedLogic/build/dist/js/developmentLibrary/sharedLogic.d.mts`. [Development Guide](Development-Guide#use-shared-code-in-the-web-app) says how to export more of the Kotlin code.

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
| `.swift-format`             | Configuration of swift format                      |
| `.swiftlint.yml`            | Configuration of SwiftLint                         |
| `kotlin-js-store/`          | Lockfile that Gradle keeps for Kotlin/JS           |
| `pnpm-workspace.yaml`       | Settings for pnpm                                  |
| `scripts/`                  | Project scripts                                    |
| `wiki/`                     | Source of this wiki                                |
| `SDD/`                      | Rules for AI coding agents                         |
| `.githooks/`                | Git hooks                                          |
| `.github/`                  | Pull request templates and GitHub workflows        |

## Checks

| When                                          | What runs                                                                                              | Configuration                        |
| --------------------------------------------- | ------------------------------------------------------------------------------------------------------ | ------------------------------------ |
| Before each commit                            | `pnpm lint`, `pnpm check:types`, `pnpm test:scripts`, the web unit tests, and the desktop Kotlin tests | `.githooks/pre-commit`               |
| When you start it, and on each push to `main` | The same commands, `pnpm build`, the web and Kotlin tests, and a build of the iOS app                  | `.github/workflows/ci.yml`           |
| On each pull request                          | The **Testing** box in its description is ticked                                                       | `.github/workflows/pull-request.yml` |
| When `wiki/` changes on `main`                | This wiki is published                                                                                 | `.github/workflows/publish-wiki.yml` |

| Tool              | Checks                                                    | Configuration                          |
| ----------------- | --------------------------------------------------------- | -------------------------------------- |
| TypeScript        | Types, with the strictest options                         | `tsconfig.base.json`                   |
| ESLint            | TypeScript, React, and accessibility                      | `eslint.config.ts`                     |
| Prettier          | Formatting                                                | `.prettierrc.json`                     |
| Stylelint         | SCSS                                                      | `.stylelintrc.json`                    |
| detekt and ktlint | Kotlin and Compose, and the format of Kotlin              | `config/detekt/detekt.yml`             |
| Vitest            | The functions of the web app, with coverage limits        | `webApp/vitest.config.ts`              |
| Playwright        | The built web app in a browser, at desktop and phone size | `webApp/playwright.config.ts`          |
| Android Lint      | The manifest, resources, and code of the Android app      | `androidApp/build.gradle.kts`          |
| Kotlin compiler   | Warnings, which are errors                                | `gradle/build-logic/`                  |
| swift format      | The format of Swift                                       | `.swift-format`                        |
| SwiftLint         | Swift, and unused code in it                              | `.swiftlint.yml`                       |
| Swift compiler    | Warnings, which are errors                                | `iosApp/Configuration/Config.xcconfig` |
| SDD check         | The agent rules, skills, and this wiki                    | `scripts/check-sdd.ts`                 |

No check builds the Android and desktop apps yet, and the check before each commit runs only the web unit tests and the desktop Kotlin tests, so [run them yourself](Development-Guide#run-the-tests) before you open a pull request.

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

## Swift checks

`pnpm lint` runs `pnpm lint:swift` on macOS. That script checks the Swift files in `iosApp/iosApp` with `swift format` and SwiftLint. Neither command is given a config path. `swift format` looks for `.swift-format` in the file’s folder and then in each parent folder, so it finds the file at the repository root. SwiftLint loads `.swiftlint.yml` from the current directory, which is the repository root. Xcode does not run SwiftLint.

```mermaid
flowchart TD
  lint["pnpm lint"] --> lintSwift["pnpm lint:swift"]
  lintSwift --> lintScript["scripts/lint-swift.ts"]
  lintScript --> format["swift format lint"]
  format --> formatConfig[".swift-format"]
  lintScript --> swiftlintLint["swiftlint lint"]
  swiftlintLint --> lintConfig[".swiftlint.yml"]
  checkSwift["pnpm check:swift"] --> checkScript["scripts/check-swift.ts"]
  checkScript --> xcodebuild["xcodebuild"]
  xcodebuild --> analyze["swiftlint analyze"]
  analyze --> lintConfig
```

- `pnpm lint:swift` runs `swift format lint` with every rule in `.swift-format`, then `swiftlint lint`. `pnpm lint:fix` first runs `swift format format` and `swiftlint lint --fix`. On other systems those checks are skipped.
- `pnpm check:swift` builds the iOS app, then runs `swiftlint analyze` with the compiler log. Analyze uses the `analyzer_rules` in `.swiftlint.yml` to find unused code.
- You do not install SwiftLint. `scripts/swiftlint.ts` downloads a fixed version the first time it is needed, and verifies its checksum. `swift format` comes with Xcode.
- The compiler uses the Swift 6 mode. That and the other strict settings are in `iosApp/Configuration/Config.xcconfig`. Settings in the Xcode project would override them, so `pnpm test:scripts` fails if it sets one of them too.
- The pre-commit hook runs `pnpm lint`. CI on macOS runs `pnpm lint:swift` and `pnpm check:swift`.
