# Architecture

## Overview

The apps share as much Kotlin code as they can. Android, iOS, and desktop share both their logic and their screens. The web app shares only the logic, and has its own screens in React.

```mermaid
flowchart BT
  logic["sharedLogic: Kotlin logic"] --> models["sharedViewModels: screen state"] --> ui["sharedUI: Compose screens"]
  ui --> android["androidApp"]
  ui --> ios["iosApp"]
  ui --> desktop["desktopApp"]
  logic -- JavaScript library --> web["webApp: React screens"]
```

- **`sharedLogic`:** code with no user interface, built for Android, iOS, the JVM, and JavaScript.
- **`sharedUI`:** screens in Compose Multiplatform, built for Android, iOS, and the JVM. It includes `sharedLogic`, so the apps depend on this module only.
- **`androidApp`:** the Android app. Its activity shows the shared `App` screen.
- **`sharedViewModels`:** the state of each screen, for Android, iOS, and the JVM.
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

`Greeting.greet()` asks `getPlatform()` for the platform name, then asks `getDictionary()` for the hello text. The greeting code is the same on every platform. Only the name changes. All text that users see is in `sharedLogic/src/commonMain/i18n/`. Apps call `getDictionary()`. If a language misses a string, the build fails.

Android, iOS, and desktop depend on `sharedUI`, and `sharedUI` depends on `sharedLogic` through `sharedViewModels`. The Compose `App` screen takes its texts from `getDictionary()` and its state from `KuralViewModel`. The web app has React screens, so it cannot use `sharedUI`. `pnpm build:shared` compiles `sharedLogic` to a JavaScript library, and `webApp/package.json` links to that library. Only declarations marked `@JsExport` are visible to JavaScript, such as `Greeting`, `getDictionary`, `getColor`, and `TextRole`. `Platform` stays a Kotlin API. The web still gets the browser name, because `Greeting.greet()` uses it internally.

To see what the web app can import, run `pnpm build:shared` and read `sharedLogic/build/dist/js/developmentLibrary/sharedLogic.d.mts`. [Development Guide](Development-Guide#use-shared-code-in-the-web-app) says how to export more of the Kotlin code.

## Colors

Every color comes from `sharedLogic/src/commonMain/kotlin/org/uyil/thirukkural/colors/`. Apps ask for a color by its use, not by a hex value. `ColorRole` names that use, such as `Background`, `Text`, or `Primary`. `ColorTheme` names the brand color. Gold is the default. `getColor(role, isDark, theme)` returns the hex color for that role in light or dark.

Page and text colors are fixed in `Neutrals.kt`, one set for light and one for dark. A theme changes only `primary`, `on-primary`, and `primary-background`. `Accent` makes 10 shades from the theme seed, then picks the first shades that stay readable on the page. Success, warning, error, and info use the same shade process from their own seeds, so a theme cannot change a status color.

```mermaid
flowchart TD
  role["ColorRole and ColorTheme"] --> getColor["getColor"]
  mode["light or dark"] --> getColor
  neutrals["Neutrals.kt"] --> getColor
  accent["Accent shades from the theme seed"] --> getColor
  getColor --> compose["ThirukkuralTheme"]
  getColor --> web["_tokens.scss"]
  compose --> nativeApps["Android, iOS, and desktop Compose screens"]
  web --> webApp["webApp CSS variables"]
```

Android, iOS, and desktop still show the shared Compose `App` screen. `App` wraps that screen in `ThirukkuralTheme`. The theme follows the device light or dark setting, calls `getColor` for each role, and fills a Material `ColorScheme`. Screens then read `MaterialTheme.colorScheme`. Material has no success, warning, or info colors, so `ColorScheme.getStatusColor` asks `getColor` for those roles. Android `colors.xml` holds only the page color of the launch window, before Compose starts. iOS SwiftUI currently hosts that same Compose screen, so the Swift files do not call `getColor`. The `SharedUI` framework does not export `sharedLogic` to Swift.

The web app cannot use `ThirukkuralTheme`. When the app is built, `webApp/src/styles/sharedTokens.ts` calls `getColor` for every `ColorRole` and passes the colors to SCSS. `webApp/src/styles/_tokens.scss` writes them as CSS variables such as `--color-primary`, once for light and once for dark, and the browser picks the set that matches the device. Other styles then use those variables, such as `var(--color-text)` and `var(--color-background)`.

[Development Guide](Development-Guide#change-a-color-or-theme) says how to change a color or add a theme. `pnpm check:sdd` fails if `SDD/design/DESIGN.md`, or the Android launch colors, differ from `getColor`.

## Typography

The font, size, and line height of every text style come from `sharedLogic/src/commonMain/kotlin/org/uyil/thirukkural/typography/TextRole.kt`. `TextRole` names the use: `Couplet`, `CoupletLarge`, `Title`, `Body`, and `Caption`. Couplets and titles use Tiro Tamil. Body and caption use the system font, so `fontFamily` is `null` for those two. `tokenName` is the name in the design file and in CSS, such as `couplet-large`.

```mermaid
flowchart TD
  textRole["TextRole"] --> composeType["ThirukkuralTheme typography"]
  textRole --> webFonts["_tokens.scss"]
  tiroCompose["Tiro Tamil in sharedUI"] --> composeType
  tiroWeb["@fontsource/tiro-tamil"] --> webFonts
  composeType --> nativeApps["Android, iOS, and desktop Compose screens"]
  webFonts --> webApp["webApp CSS variables"]
```

`ThirukkuralTheme` also builds the Material typography from `TextRole`. Couplet lines use `MaterialTheme.typography.couplet`, which is `displaySmall` with the couplet size and Tiro Tamil, or `coupletLarge` in a wide window. Titles use `headlineSmall`. Body uses `bodyLarge`, and captions use `bodyMedium`. The Compose apps load Tiro Tamil from `sharedUI/src/commonMain/composeResources/font/`. Android and iOS already have a Tamil system font, so body and caption keep the system font there. Desktop checks whether the system can draw a Tamil letter, and uses Tiro Tamil for body and caption when it cannot.

The web app loads Tiro Tamil from `@fontsource/tiro-tamil`. When the app is built, `webApp/src/styles/_tokens.scss` gets every `TextRole` from `webApp/src/styles/sharedTokens.ts` too, and writes a CSS variable such as `--font-couplet` for each, with the size in `rem`. Couplet and title variables start with Tiro Tamil. Body and caption variables list the system fonts first, and end with Tiro Tamil, so a browser downloads it for other text only when the device has no Tamil font. Other styles then use those variables, such as `font: var(--font-couplet)`.

[Development Guide](Development-Guide#change-a-text-style) says how to change a text style. `pnpm check:sdd` fails if `SDD/design/DESIGN.md` differs from `TextRole`.

## Spacing and corners

Spaces and sizes come from `Space.kt`, and corner sizes from `Corner.kt`, both in `sharedLogic/src/commonMain/kotlin/org/uyil/thirukkural/layout/`. They reach the apps in the same way as the text styles. Compose screens use `Space.Md.dp`, and `ThirukkuralTheme` gives the corners to Material. In the web app, `webApp/src/styles/_tokens.scss` writes CSS variables such as `--spacing-md` and `--rounded-md`.

From a window width of 840 on, every app shows the couplet in the larger `CoupletLarge` style. `Space.WideWindow` holds that width.

The couplets, their spelling in English letters, and their explanations are JSON files in `sharedLogic/src/commonMain/texts/`. To correct a text, find it by the number of its couplet, edit it, and build. Gradle turns the files into Kotlin lists in the `generateTexts` task, so the apps read no files, and the build stops if a text is missing.

A couplet always has two lines, with four words in the first and three in the second. `Kural` refuses any other text, and when a window is too narrow, every app makes the text smaller instead of wrapping it.

## Motion

Durations and easings come from `Motion.kt` in `sharedLogic/src/commonMain/kotlin/org/uyil/thirukkural/motion/`. Compose screens use `enterTransition`, `exitTransition`, and `Motion.toSpec()`. In the web app, `webApp/src/styles/_tokens.scss` writes variables such as `--motion-enter`, and sets them to `0s` for people who prefer less motion.

## Repository layout

| Path                        | Contents                                           |
| --------------------------- | -------------------------------------------------- |
| `sharedLogic/`              | Shared logic                                       |
| `sharedUI/`                 | Shared screens                                     |
| `sharedViewModels/`         | State of the shared screens                        |
| `androidApp/`               | Android app                                        |
| `iosApp/`                   | iOS app                                            |
| `desktopApp/`               | Desktop app                                        |
| `webApp/`                   | Web app                                            |
| `gradle/libs.versions.toml` | Versions of the Kotlin and Android dependencies    |
| `gradle/build-logic/`       | The `strict-kotlin` plugin, and our Gradle tasks   |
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

| When                                          | What runs                                                                                                              | Configuration                        |
| --------------------------------------------- | ---------------------------------------------------------------------------------------------------------------------- | ------------------------------------ |
| Before each commit                            | `pnpm lint`, `pnpm check:types`, `pnpm test:scripts`, the web unit tests, and the build logic and desktop Kotlin tests | `.githooks/pre-commit`               |
| When you start it, and on each push to `main` | The same commands, `pnpm build`, the web and Kotlin tests, and a build of the iOS app                                  | `.github/workflows/ci.yml`           |
| On each pull request                          | The **Testing** box in its description is ticked                                                                       | `.github/workflows/pull-request.yml` |
| When `wiki/` changes on `main`                | This wiki is published                                                                                                 | `.github/workflows/publish-wiki.yml` |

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

No check builds the Android and desktop apps yet, and the check before each commit runs only the web unit tests and the build logic and desktop Kotlin tests, so [run them yourself](Development-Guide#run-the-tests) before you open a pull request.

## Kotlin checks

Gradle reads `settings.gradle.kts` first. That file includes `gradle/build-logic`, so each Kotlin module can apply `strict-kotlin`. The plugin makes compiler warnings fail the build, and it runs detekt with every rule. `config/detekt/detekt.yml` holds the only exceptions.

```mermaid
flowchart TD
  settings["settings.gradle.kts"] --> includeBuild["includeBuild gradle/build-logic"]
  includeBuild --> plugin["strict-kotlin"]
  plugin --> modules["Root project, androidApp, desktopApp, sharedLogic, sharedViewModels, sharedUI"]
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
- `sharedLogic`, `sharedViewModels`, and `sharedUI` also turn on explicit API mode in their own `build.gradle.kts` files. That setting is outside the plugin.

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
