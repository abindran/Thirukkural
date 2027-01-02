# AI Agents

AI coding agents working in this repository follow the rules in `SDD/`. `CLAUDE.md` and `AGENTS.md` send each agent to `SDD/AI_ROOT.md`, which has the main rules and the list of skills.

## SDD-anchored development

`SDD/` is the source of truth for how this repository is developed, and the code must always match it. For every task, an agent:

1. **Reads** the main rules and the skills that match the task.
2. **Changes** the code by following them. If your request conflicts with a rule, the agent asks you to decide.
3. **Syncs** `SDD/` in the same change when something in it is no longer true.
4. **Verifies** the result with the checks and tests.

The same applies when you change the code yourself: update `SDD/` in the same pull request. The checks cannot tell when a rule is out of date, so look for that when you review.

Agents do not write code comments, apart from documentation comments such as KDoc, and they leave existing comments alone. You can add comments yourself wherever they help.

## Plan a feature

A new feature goes through four stages. The agent waits for your approval after each of the first two, before it writes any code.

```mermaid
flowchart LR
  spec["Use cases and acceptance criteria"] -- you approve --> layout["Wireframes"]
  layout -- you approve --> tests["Failing tests"]
  tests --> code["Code"]
```

To start one yourself, type `/sdd-feature-spec <feature>`. A change without a new layout skips the wireframes, and a bug fix starts with a failing test.

| File                             | Holds                                                     |
| -------------------------------- | --------------------------------------------------------- |
| `SDD/specs/<feature>.yml`        | The use cases, and numbered criteria for how it must work |
| `SDD/design/screens/<screen>.md` | The approved wireframes of a screen                       |

A use case is a user story: "As a student, I want to find a couplet by a word, so that I can quote it." Each criterion below it covers all four apps, and lists those where it is still `planned`, or where it must be checked by hand (`manual`). Every other app needs a test that starts with the number of the criterion, such as `KURAL-1`. `pnpm check:sdd` names the apps that have none.

## Skills

A skill is a set of instructions that an agent loads only for the tasks that need it. Skills use the [Agent Skills format](https://agentskills.io/specification).

| Skill                                     | Use                                                                                                                             |
| ----------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------- |
| `sdd-feature-spec`                        | Type `/sdd-feature-spec <feature>` to plan a feature, from use cases to acceptance criteria                                     |
| `sdd-screen-design`                       | Type `/sdd-screen-design <screen>` to draw the wireframes of a screen                                                           |
| `web-development`                         | Loads by itself when the agent works on the web app or the scripts                                                              |
| `kotlin-development`                      | Loads by itself when the agent works on Kotlin code, the Android app, or the Gradle build                                       |
| `swift-development`                       | Loads by itself when the agent works on the iOS app                                                                             |
| `translations`                            | Loads by itself when the agent adds or translates text in any app                                                               |
| `git`                                     | Loads by itself when the agent works with branches, commits, or pull requests. The [Contributing](Contributing) page sums it up |
| `gradle-best-practices`                   | Ask "check my build" to compare the Gradle build with the official best practices                                               |
| `gradle-wrapper-upgrade`                  | Ask "upgrade the Gradle wrapper" to move to a newer Gradle version                                                              |
| `jetpack-compose-performance`             | Ask "why does this screen stutter?" to find and fix slow Compose screens                                                        |
| `kotlin-tooling-native-build-performance` | Ask "why is the iOS build slow?" to find and fix slow iOS builds                                                                |
| `navigation-3`                            | Loads by itself when the agent adds a screen or changes the navigation                                                          |
| `adaptive`                                | Loads by itself when the agent designs for tablets and large windows                                                            |
| `testing-setup`                           | Ask "set up tests for the screens" to plan and add them                                                                         |
| `r8-analyzer`                             | Ask "turn on code shrinking" to make the Android release smaller                                                                |
| `play-policy-insights`                    | Ask "check the Play policies" before you publish the Android app                                                                |
| `swift-concurrency`                       | Loads by itself when the agent works on Swift code that runs in parallel                                                        |
| `swiftui-pro`                             | Loads by itself when the agent works on SwiftUI views                                                                           |

The ones after `git` come from [Gradle](https://github.com/gradle/gradle-skills), [Google](https://github.com/android/skills), the [Kotlin team](https://github.com/Kotlin/kotlin-agent-skills), [Antoine van der Lee](https://github.com/AvdLee/Swift-Concurrency-Agent-Skill), and [Paul Hudson](https://github.com/twostraws/SwiftUI-Agent-Skill). If one of them disagrees with the rules of this repository, these rules win. `SDD/skills/thirdparty/SOURCES.md` records their versions.

## MCP servers

MCP servers give an agent extra tools. This repository sets up two, for Claude Code in `.mcp.json` and for Cursor in `.cursor/mcp.json`:

| Server               | Use                                                                                       |
| -------------------- | ----------------------------------------------------------------------------------------- |
| `kotlin-docs`        | Searches and reads the official Kotlin documentation                                      |
| `compose-hot-reload` | Takes screenshots of the running desktop app, clicks in it, and reloads it after a change |

The agent may ask you to approve them the first time. Other tools can find `.mcp.json` too, such as GitHub Copilot in Android Studio. To let an agent see the desktop app, start it with `./gradlew :desktopApp:hotRun`.

## Add a skill

1. Create a folder with a `SKILL.md` file. Put your own skill in `SDD/skills/`, and one from another project in `SDD/skills/thirdparty/`.
2. For a skill from another project, include its license and add it to `SDD/skills/thirdparty/SOURCES.md`. Do not edit the skill itself.
3. List it in `SDD/AI_ROOT.md`.
4. Run `node SDD/scripts/link-skills.ts`, so that Claude Code finds it as `/<skill-name>`. Commit the link it creates in `.claude/skills/`.
5. Run `pnpm check:sdd` to confirm that everything is valid.
