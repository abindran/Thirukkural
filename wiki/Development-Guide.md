# Development Guide

## Choose where code goes

| Code                             | Place                         |
| -------------------------------- | ----------------------------- |
| Logic that every app needs       | `sharedLogic/src/commonMain/` |
| A screen for Android and desktop | `sharedUI/src/commonMain/`    |
| A screen for iOS                 | `iosApp/iosApp/`              |
| A screen for the web             | `webApp/src/`                 |
| Something only one app needs     | The folder of that app        |

## Use a platform feature in shared code

1. Declare an `expect` function in `sharedLogic/src/commonMain/`.
2. Add an `actual` function in `androidMain`, `iosMain`, `jvmMain`, and `jsMain`. The build fails if one is missing.

`Platform.kt` and the files named after it, such as `Platform.ios.kt`, show the pattern.

## Use shared code in the web app

Mark the Kotlin class or function with `@JsExport`, as `Greeting.kt` does. Then run `pnpm build:shared`, which also generates its TypeScript types, and import it:

```ts
import { Greeting } from 'sharedLogic';
```

Run `pnpm build:shared` again after each change to the Kotlin code.

If `sharedLogic` ever needs an npm package, add that package to `webApp/package.json` too. pnpm links to the generated library, but does not install what it depends on.

## Add or translate text

The text of every app is in `sharedLogic/src/commonMain/i18n/`, with one JSON file for each language, so each text is translated only once.

1. Add the text to the JSON file of each language, such as `sharedLogic/src/commonMain/i18n/en.json`, and then under the same name to `Dictionary.kt` and `TextDictionary.kt`. To change a text, only edit the JSON files. The build fails if a language misses one.
2. Add it to `DictionaryTest.kt`.
3. Read it with `getDictionary()`, in Kotlin or in TypeScript. For the web app, run `pnpm build:shared` first.

`pnpm lint` reports text written directly in any app. In Kotlin and Swift, it reports every string that has a letter. If users never see the string, or it must not be translated, end the line with `// No I18N`.

The name under the app icon is the exception. Android, iOS, and the browser tab read it from their own files.

## Style the web app

Write SCSS only, in a file beside the component, such as `webApp/src/components/Greeting/Greeting.scss`. Styles for the whole page go in `webApp/src/styles/global.scss`, and `webApp/src/styles/_reset.scss` removes the differences between browsers, such as their margins. Use `rem` or `em` for font sizes, CSS variables such as `var(--color-primary)` for colors, and kebab-case for classes and animations. `pnpm lint` reports the rest.

The app supports browsers from late 2020 on, which `build.target` in `webApp/vite.config.ts` lists. Check that they have a new CSS or JavaScript feature before you use it.

## Change a color or theme

Every color comes from `sharedLogic/src/commonMain/kotlin/org/uyil/thirukkural/colors/`, so a change there reaches the apps that use it. [Architecture](Architecture#colors) shows how each app reads those colors.

1. To add a theme, add its name and one color to `ColorTheme.kt`. The other shades are made from that color. To change a page or text color, edit `Neutrals.kt`.
2. Run `pnpm test:kotlin:jvm-js`. The tests fail if a theme is hard to read.
3. If a color of the default theme changed, copy it to `SDD/design/DESIGN.md`. If it is the page color, copy it to the two `colors.xml` files in `androidApp/src/main/res/` too, which color the launch screen. `pnpm check:sdd` lists the differences.

The web app reads the colors and text styles when it is built, so restart `pnpm start` to see a change there.

## Change a text style

The font, size, and line height of every text style are in `sharedLogic/src/commonMain/kotlin/org/uyil/thirukkural/typography/TextRole.kt`. [Architecture](Architecture#typography) shows how each app reads those styles.

1. Change the style there, and copy it to `SDD/design/DESIGN.md`. `pnpm check:sdd` lists the differences.
2. Run `pnpm test:kotlin:jvm-js`. The tests fail if a line is too low for Tamil letters.

The font file of Tiro Tamil is in `sharedUI/src/commonMain/composeResources/font/` for the Compose apps. The web app gets it from the `@fontsource/tiro-tamil` package.

## Change a space or corner

1. Change it in `Space.kt` or `Corner.kt`, in `sharedLogic/src/commonMain/kotlin/org/uyil/thirukkural/layout/`, and copy it to `SDD/design/DESIGN.md`. `pnpm check:sdd` lists the differences.
2. Run `pnpm test:kotlin:jvm-js`, and look at the apps in a narrow and a wide window.

## Change the iOS app

Build new iOS screens in SwiftUI, in `iosApp/iosApp/`. Keep logic in `sharedLogic/`, so that every app behaves the same. The app still shows the Compose screen from the project template, until the first SwiftUI screen replaces it.

1. Run `pnpm lint:fix`. It formats the Swift code and fixes what it can, then reports the rest.
2. Run `pnpm check:swift`. It builds the app and finds unused code, which `pnpm lint` cannot do.
3. Fix the code that they report. Do not turn off a rule in `.swift-format` or `.swiftlint.yml`.

The pre-commit hook does not run `pnpm check:swift`, so run it yourself. Do the same after you rename something in `sharedUI/` that the Swift code uses. [Architecture](Architecture#swift-checks) shows how these checks work.

## Add a dependency

For Kotlin and Android:

1. Add its version and its library to `gradle/libs.versions.toml`.
2. Use it in the `build.gradle.kts` file of the module, such as `implementation(libs.kotlinx.coroutinesSwing)`. Each `-` in the library's name becomes a `.`.

For the web app:

```sh
pnpm --filter webApp add <package>
```

If pnpm reports an ignored build script, allow or refuse it in `pnpm-workspace.yaml`.

## Run the tests

`pnpm test` runs all the tests, and `pnpm test:kotlin` only the Kotlin ones. To test one platform:

| Platform           | Command                                                                                                                |
| ------------------ | ---------------------------------------------------------------------------------------------------------------------- |
| Android            | `./gradlew :sharedUI:testAndroidHostTest :sharedLogic:testAndroidHostTest :sharedViewModels:testAndroidHostTest`       |
| Desktop            | `./gradlew :sharedUI:jvmTest :sharedLogic:jvmTest :sharedViewModels:jvmTest`                                           |
| Kotlin for the web | `./gradlew :sharedLogic:jsTest`                                                                                        |
| iOS                | `./gradlew :sharedUI:iosSimulatorArm64Test :sharedLogic:iosSimulatorArm64Test :sharedViewModels:iosSimulatorArm64Test` |

Tests in `commonTest` run on every platform. Put a test for one platform in its own folder, such as `iosTest`. The tests of the Compose screens are in `sharedUI/src/jvmTest/`. They draw a screen without opening a window, and run only on desktop.

`pnpm test:web` tests the web app. Vitest runs the tests in `webApp/tests/unit/`, which call functions directly. Playwright runs those in `webApp/tests/browser/`, which open the built app at desktop and phone size. While you work, `pnpm --filter webApp test:watch` runs the first type again after each change, and `pnpm --filter webApp test:browser --ui` shows the second type in a window.

## Package the desktop app

```sh
./gradlew :desktopApp:packageDistributionForCurrentOS
```

It makes an installer for the system you run it on: DMG on macOS, MSI on Windows, or DEB on Linux.

## Upgrade Gradle

Do not edit the files in `gradle/wrapper/` by hand, because Gradle generates them. Ask an AI agent to "upgrade the Gradle wrapper", which loads the [skill](AI-Agents#skills) for it, or follow the [Gradle guide](https://docs.gradle.org/current/userguide/gradle_wrapper.html#sec:upgrading_wrapper).

## Edit this wiki

1. Edit or add a page in `wiki/`. Edits made on GitHub's wiki pages are overwritten.
2. List a new page in `wiki/_Sidebar.md` and `wiki/Home.md`.
3. Link to other pages by file name without `.md`, such as `[Architecture](Architecture)`.
4. Run `pnpm lint`. It warns about paths, commands, and links that do not exist.

The wiki is published when the change reaches `main`.
