# AI Root

Entry point for AI agents working in this repository. All paths are relative to the repository root.

## SDD-anchored development

`SDD/` is the source of truth for how this repository is developed, and the code must always match it. Every task follows these steps:

1. **Read:** before acting, and again when the scope changes, load every match in [Skills](#skills), and read the [design](#design) and [spec](#specs) files when they apply. Load a skill with your skill tool if you have one that lists it, or else read its full `SKILL.md`. NEVER do both, or load a skill again while its text is still in your context. Load files it references only when needed.
2. **Change:** follow what you read. If the request conflicts with `SDD/`, or `SDD/` and the code already disagree, tell the user and let them decide.
3. **Sync:** in the same change, update every statement in `SDD/` that is now wrong or incomplete. Record lasting decisions from the user too. State each rule once, in the file that owns it.
4. **Verify:** run the checks in [Verify](#verify). They do not catch outdated meaning, so review that yourself.

A task is not done until `SDD/` is in sync, without exception.

## Feature flow

A new feature or screen, or a change to how one behaves, goes through these stages in order. NEVER start a stage before the one above it is done.

1. **Use cases and acceptance criteria:** user stories that say who needs what and why, and how the feature must behave in every app. Use the `sdd-feature-spec` skill. The user approves them.
2. **Layout:** the ASCII wireframes, only if a screen or its layout changes. Use the `sdd-screen-design` skill. The user approves them.
3. **Tests:** at least one for each criterion, in each app that is built now, failing because the code is missing.
4. **Code:** written until the tests pass.

A bug fix that restores the approved behavior starts at stage 3. A change that affects no behavior, such as a refactor or a color, skips the first two stages, but not the rule on tests below.

## Hard rules

- ALWAYS deliver every implementation with its tests, in the same change. Cover each acceptance criterion and all new or changed logic. Start a bug fix with a test that fails because of the bug. Before a change that keeps behavior the same, make sure that tests cover the behavior. If something cannot be tested automatically, tell the user why and how you checked it. NEVER report the work as done without this. Documentation-only changes need no tests.
- ALWAYS keep the code simple. Before writing something new, look for existing code that does it, and use or extend that. NEVER leave two that do the same, or add an abstraction, layer, or option for a need that does not exist yet. Delete code that your change leaves unused.
- NEVER add a dependency for something that the language, the platform, or a few lines of code can do. Ask the user before adding one, even if a skill suggests it.
- NEVER write code comments, in Gradle scripts either. Only people add them, by hand. Configuration files such as `gradle.properties` are not code, and tool directives such as `// @ts-check` are not comments. The only exceptions are:
  - Documentation comments on what you add or change: KDoc on public declarations in `sharedLogic/`, `sharedViewModels/`, `sharedUI/`, and `gradle/build-logic/`, except tests, overrides, and `actual` declarations, and TSDoc on TypeScript exports.
  - The `No I18N` comment, which may silence only the `i18n-check` rule and the `i18n-app-check` script.
- NEVER remove or reword a comment that is already there, unless the user asks or your change makes it wrong; then tell the user.
- NEVER wrap lines for readability, in code or Markdown. Break a line only where the syntax needs it. The only exception is Kotlin, where a call with several arguments or a chain of calls may have one per line, as in the official Kotlin style.
- NEVER silence a compiler, type, or lint problem with `@Suppress`, `any`, a disable comment, a lint baseline, or a looser TypeScript, ESLint, Prettier, Stylelint, Kotlin compiler, detekt, Android Lint, Swift compiler, `swift format`, or SwiftLint config. Fix the cause.
- NEVER hardcode text that users see, in any app. Take it from the dictionaries in `sharedLogic/`, as the `translations` skill describes.
- NEVER rely on memory for the APIs or settings of Kotlin Multiplatform, Compose, Gradle, or another library. Look them up in the official documentation for the version in use. For Kotlin, use the `kotlin-docs` MCP server if you have it.
- ALWAYS write TypeScript in `webApp/`, `scripts/`, and `SDD/scripts/`. NEVER add JavaScript files.
- ALWAYS write SCSS. NEVER add `.css` files or a `<style>` block.
- ALWAYS use `pnpm`. NEVER use `npm`, `npx`, or `yarn` directly, or commit their lockfiles. The only exception is `kotlin-js-store/yarn.lock`, which the Kotlin Gradle plugin manages.
- Updating `wiki/`, the GitHub wiki source written for people, is optional. Write its instructions for macOS only. NEVER treat it as a source of rules.

## Skills

- `SDD/skills/sdd-feature-spec/SKILL.md`: planning or building a new feature or screen, changing how one behaves, or any change to a use case or acceptance criterion. The user can also start it with `/sdd-feature-spec <feature>`.
- `SDD/skills/sdd-screen-design/SKILL.md`: designing, redesigning, or planning the layout of a screen or a shared part, such as the navigation, or building a screen that has no screen file. The user can also start it with `/sdd-screen-design <screen>`.
- `SDD/skills/web-development/SKILL.md`: any work in `webApp/`, `scripts/`, or `SDD/scripts/`, or on the TypeScript, ESLint, Prettier, or Stylelint config.
- `SDD/skills/kotlin-development/SKILL.md`: any work in `androidApp/`, `desktopApp/`, `sharedLogic/`, `sharedViewModels/`, `sharedUI/`, or `gradle/`, or on the Kotlin compiler, detekt, or Android Lint config.
- `SDD/skills/swift-development/SKILL.md`: any work in `iosApp/`, or on the Swift compiler, `swift format`, or SwiftLint config.
- `SDD/skills/translations/SKILL.md`: adding, changing, or translating text that users see in any app, including the couplets and their meanings, or adding a language.
- `SDD/skills/git/SKILL.md`: any branch, commit, rebase, push, pull request, or tag work.
- `SDD/skills/thirdparty/adaptive/SKILL.md`: designing or fixing a screen for tablets, foldables, or large windows.
- `SDD/skills/thirdparty/gradle-best-practices/SKILL.md`: auditing the Gradle build, or fixing it to follow the official best practices.
- `SDD/skills/thirdparty/gradle-wrapper-upgrade/SKILL.md`: upgrading the Gradle wrapper or the Gradle version of the build.
- `SDD/skills/thirdparty/jetpack-compose-performance/SKILL.md`: finding or fixing slow or stuttering Compose screens.
- `SDD/skills/thirdparty/kotlin-tooling-native-build-performance/SKILL.md`: finding or fixing slow iOS or Kotlin/Native builds, on a Mac or in CI.
- `SDD/skills/thirdparty/navigation-3/SKILL.md`: adding a second screen, or changing how the app moves between screens.
- `SDD/skills/thirdparty/play-policy-insights/SKILL.md`: checking the Android app against the Google Play policies before a release. Only when the user asks.
- `SDD/skills/thirdparty/r8-analyzer/SKILL.md`: turning on or fixing code shrinking in the Android release build.
- `SDD/skills/thirdparty/swift-concurrency/SKILL.md`: writing or fixing Swift code that uses `async`, tasks, or actors, or fixing a concurrency error of the Swift compiler.
- `SDD/skills/thirdparty/swiftui-pro/SKILL.md`: writing or reviewing SwiftUI views in `iosApp/`.
- `SDD/skills/thirdparty/testing-setup/SKILL.md`: adding a kind of test that the apps do not have yet, such as tests on an Android device.

If a third-party skill disagrees with any other rule in `SDD/`, the other rule wins.

To add a skill, create `SDD/skills/<skill-name>/SKILL.md` in the [Agent Skills format](https://agentskills.io/specification) and list it above with a one-line trigger. Then run `node SDD/scripts/link-skills.ts`, which links every skill from `.claude/skills/`, so that Claude Code finds it. Run it again after renaming or deleting a skill, and commit the links. NEVER edit that folder by hand or put a copy there.

A skill from another project goes in `SDD/skills/thirdparty/<skill-name>/` instead, with its license. NEVER edit it, and record its origin in `SDD/skills/thirdparty/SOURCES.md`. `scripts/check-sdd.ts` skips the commands and paths it mentions, but still checks its header. If any other file in `SDD/` mentions a path that is only an example, add it to `examplePaths` in that script.

## Design

`SDD/design/DESIGN.md` owns how the apps look. Read it before choosing a color, writing text that users see, or changing a style, component, animation, or screen in any app. It links the rules of each platform and says when to read them.

`SDD/design/screens/<screen>.md` owns the approved layout of one screen in all the apps, and the one named `shared` that of the parts every screen repeats. Read both, where they exist, before changing a screen. Change them only through the `sdd-screen-design` skill.

## Specs

`SDD/specs/<feature>.yml` owns the use cases of one feature and their acceptance criteria: how it must behave in every app, in ways that a reader or the owner would notice. Read it before changing the feature. Change it only through the `sdd-feature-spec` skill.

The web app still shows the greeting of the project template, which has no spec or screen file. Replace it with the Kural screen, and delete the greeting everywhere then.

## MCP servers

`.mcp.json` configures the servers for Claude Code, and `.cursor/mcp.json` for Cursor. ALWAYS change both together, and NEVER put a key or token in them. `pnpm test:scripts` checks that both have the same servers, apart from the `type` and the project paths, which differ between the editors.

- `kotlin-docs`: searches and reads the official Kotlin documentation.
- `compose-hot-reload`: shows and controls the running desktop app. [Check a screen](skills/kotlin-development/references/compose.md#check-a-screen) says how to use it.

## Verify

- Run `pnpm lint` after every change. It checks the formatting, the TypeScript, Kotlin, and, on macOS, Swift code, the Android resources, the styles, and hardcoded text in the apps. In `SDD/`, it finds invalid commands, paths, and skill headers, skills that are not listed above or not linked, and mistakes in the format of the design file, and colors, text styles, spaces, corners, and motion in it, or colors of the Android launch screen, that differ from the code. It also finds specs that do not match their schema, skipped tests, and criteria that an app neither tests nor lists as `planned` or `manual`. Problems in `wiki/` are only warnings. `pnpm lint:fix` fixes what it can first, and `pnpm check:sdd` runs only the checks of `SDD/` and `wiki/`.
- After changing TypeScript or Kotlin, also run `pnpm check:types`. After changing `webApp/`, or something that it uses from `sharedLogic/`, also run `pnpm build` and `pnpm test:web`.
- After changing `iosApp/`, or something that it uses from `sharedUI/`, also run `pnpm check:swift` on macOS.
- After changing `SDD/scripts/`, `scripts/`, or an MCP config, also run `pnpm test:scripts`.
- After changing Kotlin or Gradle files, also run `pnpm test:kotlin`. `pnpm test` runs all the tests.

The `.githooks/pre-commit` hook runs only `pnpm lint`, `pnpm check:types`, `pnpm test:scripts`, the web unit tests, the tests of `gradle/build-logic/`, and the desktop Kotlin tests. Keep it fast, and leave slower checks out. The CI workflow in `.github/workflows/ci.yml` also runs `pnpm build`, all web and Kotlin tests, and `pnpm check:swift`, but only after a merge to `main` or when someone starts it. So before a merge, only the hook and the checks that you run yourself can find a problem.
