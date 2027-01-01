# AI Root

Entry point for AI agents working in this repository. All paths are relative to the repository root.

## Hard rules

- ALWAYS use `pnpm`. NEVER use `npm`, `npx`, or `yarn` directly, or commit their lockfiles. The only exception is `kotlin-js-store/yarn.lock`, which the Kotlin Gradle plugin manages.
- Updating `wiki/`, the GitHub wiki source written for people, is optional. Write its instructions for macOS only. NEVER treat it as a source of rules.

## Skills

Before acting, load every skill below that matches the task. Load it with your skill tool if you have one that lists it, or else read its full `SKILL.md`.

- `SDD/skills/git/SKILL.md`: any branch, commit, rebase, push, pull request, or tag work.
- `SDD/skills/thirdparty/gradle-best-practices/SKILL.md`: auditing the Gradle build, or fixing it to follow the official best practices.
- `SDD/skills/thirdparty/gradle-wrapper-upgrade/SKILL.md`: upgrading the Gradle wrapper or the Gradle version of the build.

To add a skill, create `SDD/skills/<skill-name>/SKILL.md` in the [Agent Skills format](https://agentskills.io/specification) and list it above with a one-line trigger. Then run `node SDD/scripts/link-skills.ts`, which links every skill from `.claude/skills/`, so that Claude Code finds it. Run it again after renaming or deleting a skill, and commit the links. NEVER edit that folder by hand or put a copy there.

A skill from another project goes in `SDD/skills/thirdparty/<skill-name>/` instead, with its license. NEVER edit it, and record its origin in `SDD/skills/thirdparty/SOURCES.md`. `scripts/check-sdd.ts` skips the commands and paths it mentions, but still checks its header. If any other file in `SDD/` mentions a path that is only an example, add it to `examplePaths` in that script.

## Verify

After changing `SDD/` or `wiki/`, run `pnpm check:sdd`. It catches invalid commands, paths, and skill headers, and skills that are not listed above or not linked. Problems in `wiki/` are only warnings. After changing `SDD/scripts/` or `scripts/`, also run `pnpm test:scripts`. After changing Kotlin or Gradle files, run `pnpm test:kotlin`. `pnpm test` runs both sets of tests. The `.githooks/pre-commit` hook and the CI workflow in `.github/workflows/ci.yml` run `pnpm check:sdd` and `pnpm test:scripts`, but not the Kotlin tests.
