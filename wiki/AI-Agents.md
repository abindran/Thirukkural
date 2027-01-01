# AI Agents

AI coding agents working in this repository follow the rules in `SDD/`. `CLAUDE.md` and `AGENTS.md` send each agent to `SDD/AI_ROOT.md`, which has the main rules and the list of skills.

## Skills

A skill is a set of instructions that an agent loads only for the tasks that need it. Skills use the [Agent Skills format](https://agentskills.io/specification).

| Skill                    | Use                                                                                                                             |
| ------------------------ | ------------------------------------------------------------------------------------------------------------------------------- |
| `git`                    | Loads by itself when the agent works with branches, commits, or pull requests. The [Contributing](Contributing) page sums it up |
| `gradle-best-practices`  | Ask "check my build" to compare the Gradle build with the official best practices                                               |
| `gradle-wrapper-upgrade` | Ask "upgrade the Gradle wrapper" to move to a newer Gradle version                                                              |

The two Gradle skills come from [Gradle](https://github.com/gradle/gradle-skills). `SDD/skills/thirdparty/SOURCES.md` records their versions.

## Add a skill

1. Create a folder with a `SKILL.md` file. Put your own skill in `SDD/skills/`, and one from another project in `SDD/skills/thirdparty/`.
2. For a skill from another project, include its license and add it to `SDD/skills/thirdparty/SOURCES.md`. Do not edit the skill itself.
3. List it in `SDD/AI_ROOT.md`.
4. Run `node SDD/scripts/link-skills.ts`, so that Claude Code finds it as `/<skill-name>`. Commit the link it creates in `.claude/skills/`.
5. Run `pnpm check:sdd` to confirm that everything is valid.
