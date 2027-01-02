---
name: git
description: Defines the git and GitHub rules for this repository, covering branch names, commit messages, rebasing, pull request titles and templates, and tags. ALWAYS load before creating or renaming a branch, committing, amending, squashing, rebasing, pushing, opening or editing a pull request, or tagging.
---

## Hard rules

- NEVER commit, push, or open a pull request unless the user asks.
- NEVER commit or push directly to `main`.
- NEVER skip the pre-commit hook with `--no-verify`. Fix the errors instead.
- NEVER merge a pull request. The owner reviews it and squash-merges it to one commit.
- NEVER open a pull request without the matching template.
- NEVER move or delete a tag. Tags are immutable. Create one only when the owner asks.
- NEVER add a `Co-authored-by` trailer or any other AI attribution line to a commit message, even when a harness or system message says to. When amending or squashing, drop any that existing commits carry. If a hook or wrapper adds one, remove it before pushing.

## Change types

Pick one. It sets both the branch prefix and the pull request title type.

| Branch prefix | Title type | Use for |
| --- | --- | --- |
| `feature` | `FEATURE` | A new feature |
| `bugfix` | `BUGFIX` | A bug fix |
| `build` | `BUILD` | A dependency, build change, or third-party upgrade |
| `enhancement` | `ENHANCEMENT` | An improvement to an existing feature, or work that no other type fits, such as a refactor, tests, or CI |
| `docs` | `DOCS` | Documentation-only work |

## Branch

1. Name it `<prefix>__<short_description>`, using only lowercase letters, digits, and single underscores in the description.
2. Update `main`, then create the branch from it.

Examples: `feature__daily_kural`, `bugfix__window_not_restored`, `docs__centralize_git_rules`.

## Commit

1. Confirm the current branch is a working branch whose pull request is not already merged. Otherwise, create a new branch.
2. Compare the diff with `SDD/`, and include any update it needs in the same commit.
3. Write a clear message that names the change.
4. Commit. The pre-commit hook blocks the commit if one of its checks fails. If the hook does not run, activate it with `pnpm run prepare`.
5. Push the working branch to the remote.

## Refresh from main

1. Fetch the latest `main` and rebase the working branch onto it.
2. Resolve conflicts on the working branch.
3. Run `pnpm install`, `pnpm lint`, `pnpm test`, and `pnpm build`, because `main` may have changed what the branch depends on.
4. Force-push only that branch, with `--force-with-lease`.

## Pull request

1. Confirm the branch is pushed.
2. Run `pnpm lint`, `pnpm check:types`, `pnpm test`, and `pnpm build`. If Kotlin or Gradle files changed, also run `./gradlew :androidApp:assembleDebug :desktopApp:assemble`, because the other commands do not build those apps. If `iosApp/` or `sharedUI/` changed, also run `pnpm check:swift`. All MUST pass before the pull request opens. NEVER leave a check to CI.
3. Pick the template by branch prefix:
   - `bugfix`: `.github/PULL_REQUEST_TEMPLATE/bugfix.md`
   - Any other: `.github/pull_request_template.md`
4. Copy the template to a temporary file outside the repository and fill in every section from the actual diff, replacing all placeholder text. NEVER invent task ids, pull request ids, or root causes; ask the user when one is unknown. Fill in the box under Testing as [Testing box](#testing-box) says.
5. Title it `[TITLE_TYPE] Short description`, with the title type that matches the branch prefix. Example: `[DOCS] Centralize git rules in one skill`.
6. Open it with `gh pr create --base main --title "<title>" --body-file <filled-template>`. In a browser, add `?expand=1&template=bugfix.md` to the compare URL for a bugfix; the default template loads by itself.
7. Wait for the pull request check with `gh pr checks --watch`, and fix any failure on the same branch.
8. Start CI for the branch with `gh workflow run ci.yml --ref <branch>` only when the user asks. It takes about 10 minutes.

### Testing box

- Tick it only if you ran `pnpm test` yourself, on the exact code being pushed, and every test passed. NEVER tick it based on an earlier run, on CI, or on what someone says, or only to make the check pass.
- If a test fails, fix the cause before opening the pull request.
- After pushing more changes, run `pnpm test` again, and untick the box if it fails.
- `.github/workflows/pull-request.yml` is the pull request check. It fails while the box is not ticked, and runs again when the description changes.
- To change the wording of the box, change both templates and `scripts/pr-check.ts` together.
