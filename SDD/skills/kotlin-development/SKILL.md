---
name: kotlin-development
description: Defines how to write Kotlin and Compose code and Android resources that pass the strict compiler, detekt, ktlint, and Android Lint checks of this repository. ALWAYS load before creating, editing, reviewing, or debugging files under androidApp/, desktopApp/, sharedLogic/, sharedViewModels/, sharedUI/, or gradle/, before fixing a Kotlin compiler, detekt, ktlint, or Android Lint problem, and before changing their config.
---

## References

- [references/multiplatform.md](references/multiplatform.md): read before adding or changing shared code, its tests, a dependency, or a platform API.
- [references/compose.md](references/compose.md): read before adding or changing a composable, its state, a `ViewModel`, or a test of a screen.

## Workflow

1. Make the change.
2. Run `pnpm lint:fix`, which formats the Kotlin code too, then the checks that `SDD/AI_ROOT.md` lists under Verify. Fix what they report and rerun until all pass.
3. After changing the name or parameters of something that `iosApp/` uses from `sharedUI/`, change the Swift code too. Only `pnpm check:swift` compiles it.

`pnpm lint:kotlin` runs only detekt and Android Lint. Reports are in the `build/reports/` folder of each module. NEVER run `:sharedLogic:jsBrowserDevelopmentLibraryDistribution`, which `pnpm build:shared` runs, in one Gradle command with `compileAllKotlin`. Gradle then fails, because the tasks use the same files.

## What checks what

The `strict-kotlin` plugin in `gradle/build-logic/` sets up every module. A new module must apply it. That folder also holds the Gradle tasks of this project, whose tests `:build-logic:test` runs. Keep it on JDK 21, as `gradle/gradle-daemon-jvm.properties` does for Gradle, because an editor may build it with another JDK into the same folder.

An editor that builds it at the same time can also break its output. Gradle then misses files there, or says `Could not find implementation class 'StrictKotlinPlugin'`. Run the build again. If that does not help, Gradle has cached the broken output: get the keys of the `:build-logic:` tasks from `./gradlew help --info`, move those entries out of the build cache in the Gradle user home together with the `build/` folder of `gradle/build-logic/`, and run the build twice.

- **Compiler:** every warning is an error, for every target. Extra warnings and the check for unused return values are on. `pnpm check:types` compiles all targets.
- **detekt:** every rule is on, including ktlint for formatting and compose-rules for Compose. `config/detekt/detekt.yml` holds the only exceptions. Rules that need types run only for Android and desktop code, so review code in `iosMain` and `jsMain` more closely. The compiler errors that it mentions for `sharedLogic` and `sharedUI` come from `expect` and `actual` declarations, which it reads as one module. They are harmless.
- **Android Lint:** every check is on for the manifest, the resources, and the code of `androidApp/` and its modules, except those in the `lint` block of `androidApp/build.gradle.kts`. Three of those only report new versions, so they would fail without any change. `Registered` reports activities that are registered.

## Kotlin

- `sharedLogic/`, `sharedViewModels/`, and `sharedUI/` use the explicit API mode. Write `public` and the type on every public declaration, and make everything else `internal` or `private`.
- Keep the class behind an `actual` function `private`.
- Use a function result, or assign it to `_` if ignoring it is right.
- Import each name. NEVER use a wildcard import.
- Name a `Boolean` with `is`, `has`, or `are` first.
- Do not limit the length of lines. The rules that force line breaks are off on purpose.

## Dependencies

- Keep `detekt` on 2.x. It supports the Kotlin version of this project only in 2.0.0-alpha.8 and later. Before upgrading Kotlin, check that a detekt release supports the new version, and upgrade both together.
- Replace the alpha with the stable release once that supports the Kotlin version in use.
