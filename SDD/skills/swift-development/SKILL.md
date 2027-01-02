---
name: swift-development
description: Defines how to write Swift code for the iOS app that passes the strict compiler, swift format, and SwiftLint checks of this repository. ALWAYS load before creating, editing, reviewing, or debugging files under iosApp/, before fixing a Swift compiler, swift format, or SwiftLint problem, and before changing their config.
---

## Workflow

1. Make the change. Build screens in SwiftUI, and keep logic and the state of a screen in shared Kotlin. Before adding a screen, read [Where code goes](../kotlin-development/references/multiplatform.md#where-code-goes).
2. Run `pnpm lint:fix`, which formats the Swift code too, then the checks that `SDD/AI_ROOT.md` lists under Verify. Fix what they report and rerun until all pass.
3. For a visible change, check the app in the iOS Simulator.

These commands need macOS with Xcode. On other systems, `pnpm lint` says that it skipped the Swift checks. Ask the user to run them on a Mac, or to start CI.

## What checks what

- **Compiler:** Swift 6 mode, every warning is an error, and strict memory safety and the upcoming language features are on. The settings are in `iosApp/Configuration/Config.xcconfig`. NEVER set them in the Xcode project too, because it overrides that file. `pnpm lint:swift` fails if the project sets one of them. Android Studio can bring old ones back when it rewrites the project file, so remove them again.
- **swift format:** every rule is on, in `.swift-format`. It comes with Xcode.
- **SwiftLint:** every rule is on, except those that `.swiftlint.yml` turns off because they contradict another rule, `swift format`, or the usual Swift style, or force line breaks. `explicit_self` is left out of its `analyzer_rules` for the same reason.
- **Unused code:** `pnpm check:swift` builds the app, then runs the SwiftLint rules that need a build, such as `unused_import`.

`scripts/swiftlint.ts` downloads SwiftLint when it is first needed. To upgrade it, change the version and the checksum there together. The checksum is in the release on GitHub.

## Swift

- Declare one type per file, and name the file after it.
- Import what a file uses, and nothing else. An import is internal unless it says otherwise.
- Replace the name of an unused parameter with `_`, as in `context _: Context`.
- NEVER force unwrap, and NEVER use `try!`.
- `swiftui-pro` assumes the newest iOS, Xcode, and Swift. Before using an API it suggests, check that the deployment target of the app and the installed Xcode have it.
- Call Kotlin through the `SharedUI` framework. A top-level Kotlin function is in a class named after its file, such as `MainViewControllerKt`.

## Tests

`iosApp/` has no tests yet, because it has no SwiftUI screen. ALWAYS set them up in the same change as the first one, before writing the screen, as the [feature flow](../../AI_ROOT.md#feature-flow) requires:

1. Look up in Apple's documentation for the installed Xcode how to test a SwiftUI screen, and add a test target to `iosApp/` with what comes with Xcode.
2. Add a command that runs the tests in the iOS Simulator to `package.json`, to `pnpm test`, and to CI, and list it under Verify in `SDD/AI_ROOT.md`.
3. Add the test folder, and the form of its test names, to `scripts/spec-check.ts` and its tests, so that a criterion on iOS counts as tested there. Then add it to the table in the `sdd-feature-spec` skill.
4. Replace this list with the rules for writing these tests.

Shared logic is already tested on iOS by the Kotlin tests. Test only what a screen shows and does.
