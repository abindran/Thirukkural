---
name: sdd-feature-spec
description: Defines how to start a feature of the apps with the user, from use cases to numbered acceptance criteria that the user approves and a spec file stored in SDD, before any wireframe, test, or code. ALWAYS load before planning or building a new feature or screen, before changing how an existing one behaves, and before adding, changing, or removing a use case or acceptance criterion.
---

The input is the name of a feature, such as `kural`. If it is missing, ask for it. Choose one short word with only letters, because every test of the feature carries it. A spec is a YAML file that starts from [assets/spec-template.yml](assets/spec-template.yml) and follows [assets/spec.schema.json](assets/spec.schema.json), which owns its fields and their form. A screen belongs to the feature it serves.

One spec covers all four apps: Android, desktop, iOS, and the web.

## Hard rules

- NEVER draw a wireframe, write a test or code, or save a spec before the user approves the use cases and criteria.
- Only a clear yes to the latest version is approval. An answer to a question or a requested change is not.
- NEVER invent a need. If you are unsure that a reader or the owner wants something, ask.
- A spec says what happens, never how it looks or how it is built. Layout belongs in the screen files, and code structure in the skills.

## 1. Use cases

1. Read the spec, if it exists. For a feature that is already built, read its code and tests too.
2. List the use cases. Each has a short title, such as "Find a couplet", and one user story: as a role, I want an action, so that there is an outcome. The role is a real person, such as a reader, a student, or the owner, never "user" or "system". The outcome says why it matters to them, and does not repeat the action.
3. Say what is out of scope, if someone could expect it, and which apps get the feature, if not all.
4. Ask only the questions whose answers would change the use cases, at most 3 at a time. Wait for the answers.

Keep to what is needed now. A small feature often has a single use case.

## 2. Acceptance criteria

Write the criteria of each use case as a list below it:

- Use `when` for a trigger, `if` for mistakes and failures, and neither when it always applies. `then` says what "the app" shall do.
- Describe one behavior that someone can check without reading the code.
- Cover the normal case, and then the cases that could go wrong, such as no connection, nothing found, or nothing saved yet.
- Write a criterion once for all apps. List `apps` only if it makes no sense in the others, such as a menu bar on a phone. NEVER repeat it for each app, or let the same feature behave differently without the user's yes.
- The id is the file name in capitals and a number. NEVER renumber a criterion or reuse the number of a removed one.
- Leave out internal details, and what `SDD/design/DESIGN.md` already requires of every screen. Both need tests, but no criteria.

Show drafts to the user as sentences, not as YAML: the user story on three lines that start with "As a", "I want", and "so that", and below it each criterion after its id, as in "**KURAL-2:** If nothing matches the search, then the app shall say so." Name the apps after a criterion that is not for all. Point out any effect the user may not expect. End every round by asking whether the use cases and criteria are approved.

## 3. Store

After approval, save them as `SDD/specs/<feature>.yml`, with only what was approved. Keep the first line of the template, which connects the schema to the editor. Leave out `outOfScope` if nothing is. Two lists of apps say why a criterion has no test there:

- `planned`: approved, but not built there yet. Remove an app in the change that adds its test and code, and the field with the last one.
- `manual`: built, but it cannot be tested automatically there. Check it by hand whenever the feature changes. NEVER use it because tests are not set up yet, such as for the first SwiftUI screen. Set them up instead, as the [Swift rules](../swift-development/SKILL.md#tests) say.

When a criterion that is already built changes, save the new text together with its new test and code, not before.

## 4. Continue

1. If the feature adds a screen or changes a layout, continue with the `sdd-screen-design` skill, which returns to the next steps once the wireframe is approved.
2. Ask the user which apps to build now, if that is not clear. Keep the others `planned`. Build shared logic first, and then the screens of each app.
3. Write the tests and see them fail for the right reason. Each app needs a test for every criterion that is not `planned` or `manual` there. Start its name with the id:

   | Where | Form | Counts for |
   | --- | --- | --- |
   | `sharedLogic/src/commonTest/` | `fun kural1FindsACouplet()` | Every app |
   | Another test folder of `sharedLogic/` | The same | The app of that platform |
   | `sharedUI/` | The same | Android and desktop |
   | `webApp/tests/` | `test('KURAL-1: finds a couplet', …)` | Web |

   Tests in other places, such as `sharedViewModels/`, do not count for a criterion. The iOS app has no test folder yet. The first SwiftUI screen adds it, here and in the script.

4. Write the code until the tests pass. NEVER skip a test, or change it only to make it pass. If a criterion turns out to be wrong, stop and ask the user.

A test in `commonTest` proves only the logic. If people see the result on a screen, test that in each app too, and keep an app `planned` until its screen is built.

`pnpm check:sdd` checks every spec against the schema, and compares the ids in the specs and the tests for each app. It cannot tell whether a test proves its criterion, so review that yourself. To change the fields of a spec, change the schema, the template, and `scripts/spec-check.ts` together. That script also holds the test folders in the table above.
