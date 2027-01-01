# Contributing

Changes reach `main` through a pull request. The owner reviews it and squash-merges it.

## Pick a change type

| Branch prefix | Pull request title | Use for                                                         |
| ------------- | ------------------ | --------------------------------------------------------------- |
| `feature`     | `[FEATURE]`        | A new feature                                                   |
| `bugfix`      | `[BUGFIX]`         | A bug fix                                                       |
| `build`       | `[BUILD]`          | A dependency or build change                                    |
| `enhancement` | `[ENHANCEMENT]`    | An improvement to an existing feature, a refactor, tests, or CI |
| `docs`        | `[DOCS]`           | Documentation only                                              |

## Make the change

1. Update `main` and create a branch named `<prefix>__<short_description>`, such as `feature__daily_kural`.
2. Commit your work. Do not skip the pre-commit hook.
3. Run `pnpm lint`, `pnpm check:types`, `pnpm test`, and `pnpm build`.
4. If you changed Kotlin or Gradle files, also run `./gradlew :androidApp:assembleDebug :desktopApp:assemble`.
5. Push the branch and open a pull request titled like `[FEATURE] Add a daily kural`.
6. Wait for the checks on the pull request to pass. They do not run the Kotlin tests or build the Android, iOS, and desktop apps, so steps 3 and 4 are the only test of those.

## Pull request templates

Tick the box under **Testing** once `pnpm test` passes on your machine. If you push more changes, run it again. A check on the pull request fails until the box is ticked, and runs again by itself when you tick it.

The default template loads by itself. For a bug fix, add `?expand=1&template=bugfix.md` to the compare page URL.

The full rules are in the [git skill](https://github.com/abindran/Thirukkural/blob/main/SDD/skills/git/SKILL.md).
