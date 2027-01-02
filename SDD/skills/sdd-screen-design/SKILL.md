---
name: sdd-screen-design
description: Defines how to design a screen of the apps with the user before any code is written, from its approved acceptance criteria to ASCII wireframes that the user approves and a screen file stored in SDD, and then how to build from it. ALWAYS load before designing, redesigning, wireframing, or planning the layout of a screen or a shared part such as the navigation, and before building a screen that has no approved screen file.
---

The input is the name of a screen, such as `chapters`. If it is missing, ask for it. The navigation and anything else that every screen repeats belong to one screen file named `shared`. Design it before the first screen.

One file covers the screen in all the apps. In the web app, a screen is a page.

## Hard rules

- NEVER start before the screen has approved use cases and acceptance criteria in `SDD/specs/<feature>.yml`. If it has none, use the `sdd-feature-spec` skill first.
- NEVER write or change code, or save a screen file, before the user approves the wireframes.
- Only a clear yes to the latest wireframes is approval. An answer to a question or a requested change is not.
- NEVER invent content, such as a couplet, an explanation, or a number. Ask, or write a placeholder.
- `SDD/design/DESIGN.md` and its platform files own colors, type, spacing, components, and the habits of each platform. NEVER repeat or override their rules in a screen file. If the screen needs a new one, ask the user and record it there.
- The spec owns behavior, such as the order of a list. NEVER put it in a screen file. If the wireframe shows that a criterion is missing or wrong, return to the `sdd-feature-spec` skill.

## 1. Brief

1. Read the spec, `SDD/design/DESIGN.md`, the file of each platform that shows the screen, and the `shared` screen file and that of this screen, if they exist. For a screen that is already built, read its code too.
2. Tell the user in a few lines what you assume: who opens it and from where, the one thing they should understand or do, and the content it needs, in order of importance.
3. Ask only the questions whose answers would change the layout, at most 3 at a time. Wait for the answers.

## 2. Wireframes

1. Draw the screen in a `text` code block for a narrow and for a wide window, which `wide-window` in the design file separates. All apps follow these two. Draw another one only for an app whose layout differs, and say why.
2. Use only plain ASCII characters, because others, such as Tamil letters, break the alignment. Write a couplet as its two lines, `[first line, 4 words]` and `[second line, 3 words]`.
3. Number every area, with the same numbers in all drawings, so that the user can refer to them. Show the shared parts as one unnumbered row or column each.
4. Show realistic text lengths, and mark buttons as `[ Label ]`.
5. Below the drawings, add a table with the number, the content, where it leads, what happens when the content is missing, loading, or long, and the ids of the criteria it serves. Every criterion that the screen must show needs an area.
6. List what differs between the apps, such as a menu on desktop, or say that nothing does.
7. Draw one layout and say why it fits. Draw a second one only when the choice is truly open, and recommend one.

## 3. Discuss

After each round, redraw all wireframes in full, and list what changed. Point out a request that conflicts with the design files and let the user decide. End every round by asking whether the wireframes are approved.

## 4. Store

After approval, save the screen as `SDD/design/screens/<screen>.md`, with only what was approved:

- **Goal:** the person and the one thing they should understand or do.
- **Wireframes:** the narrow and the wide drawing, and any for one app.
- **Areas:** the table.
- **Platforms:** what differs between the apps. Leave it out if nothing does.
- **Decisions:** each choice that is not obvious, with its reason.

A stored file is always an approved one, so add no status, date, or history. It may be ahead of the code only in the apps where the criteria are still `planned`. Then ask the user which apps to build now.

## 5. Build

1. Write the tests and then the code as the last steps of the `sdd-feature-spec` skill describe, building the screen from its file with the skill for each app. Ask for any content that is still a placeholder.
2. In every app that you built, compare the running screen with the wireframes, in a narrow and a wide window where the app has both, and in light and dark. Every area must be there, in the same order and with the same priority.
3. If the layout has to differ, stop and show the user new wireframes. After approval, update the screen file in the same change as the code.
