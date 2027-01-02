# Development Guide

## Choose where code goes

| Code                                   | Place                         |
| -------------------------------------- | ----------------------------- |
| Logic that every app needs             | `sharedLogic/src/commonMain/` |
| A screen for Android, iOS, and desktop | `sharedUI/src/commonMain/`    |
| A screen for the web                   | `webApp/src/`                 |
| Something only one app needs           | The folder of that app        |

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

The text of every app is in `sharedLogic/src/commonMain/kotlin/org/uyil/thirukkural/i18n/`, so each text is translated only once.

1. Add the text to `Dictionary.kt`, then to each language, such as `EnglishDictionary.kt`. The build fails if a language misses one.
2. Add it to `DictionaryTest.kt`.
3. Read it with `getDictionary()`, in Kotlin or in TypeScript. For the web app, run `pnpm build:shared` first.

`pnpm lint` reports text written directly in any app. In Kotlin and Swift, it reports every string that has a letter. If users never see the string, or it must not be translated, end the line with `// No I18N`.

The name under the app icon is the exception. Android, iOS, and the browser tab read it from their own files.

## Style the web app

Write SCSS only, in a file beside the component, such as `webApp/src/components/Greeting/Greeting.scss`. Styles for the whole page go in `webApp/src/styles/global.scss`. Use `rem` or `em` for font sizes, hex values for colors, and kebab-case for classes and animations. `pnpm lint` reports the rest.

## Change the iOS app

Screens belong in `sharedUI/`. Write Swift in `iosApp/iosApp/` only to start the app, or to use something that only iOS has.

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

| Platform | Command                                                                        |
| -------- | ------------------------------------------------------------------------------ |
| Android  | `./gradlew :sharedUI:testAndroidHostTest :sharedLogic:testAndroidHostTest`     |
| Desktop  | `./gradlew :sharedUI:jvmTest :sharedLogic:jvmTest`                             |
| Web      | `./gradlew :sharedLogic:jsTest`                                                |
| iOS      | `./gradlew :sharedUI:iosSimulatorArm64Test :sharedLogic:iosSimulatorArm64Test` |

Tests in `commonTest` run on every platform. Put a test for one platform in its own folder, such as `iosTest`.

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
