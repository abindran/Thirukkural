---
name: web-development
description: Defines how to write TypeScript, React, and SCSS that stay simple and pass the strict type and lint checks of this repository, and how to use the shared Kotlin code in the web app. ALWAYS load before creating, editing, reviewing, or debugging files under webApp/, scripts/, or SDD/scripts/, before fixing a type or lint error, and before changing the TypeScript, ESLint, Prettier, or Stylelint config or an npm dependency.
---

## Workflow

1. Make the change.
2. Run `pnpm lint:fix`, which formats and lints, then the checks that `SDD/AI_ROOT.md` lists under Verify. Fix what they report and rerun until all pass.
3. For a visible change, check the page on the dev server, which `pnpm start` runs at port 8080. Run it in the background, and stop it when the task is done, but only if you started it.

## TypeScript

`tsconfig.base.json` holds the compiler options that every project shares. `tsconfig.json` covers the scripts and the root config files, `webApp/tsconfig.json` the code that runs in the browser, `webApp/tsconfig.node.json` the config files of Vite, Vitest, and Playwright and the code that only they load, and `webApp/tests/tsconfig.json` the tests. NEVER add Node.js types to the browser code.

The strict checks that most often need different code:

- Indexed access such as `list[0]` can be `undefined`. Handle that case.
- Conditions must be explicit: write `title !== undefined`, not `title`, for an optional string.
- Every function except an inline callback needs an explicit return type. A component returns `ReactElement`.
- `enum`, `namespace`, and constructor parameter properties are errors. Use an `as const` object or a union type instead of an `enum`.

## Tests

Before writing or changing a test of the web app, read [references/tests.md](references/tests.md).

The scripts use the test runner of Node.js instead. Put the tests of `scripts/` in `scripts/tests/`, and those of `SDD/scripts/` beside the script. `pnpm test:scripts` runs no others.

## React

Before writing, changing, or reviewing a component or hook, read [references/react.md](references/react.md). It keeps the code simple as the app grows.

## Shared Kotlin code

The types of `sharedLogic` exist only after Gradle generates them, so `pnpm lint` and `pnpm check:types` run `pnpm build:shared` first. Keep that step, or both fail in CI and in fresh clones. After changing the Kotlin code, run `pnpm build:shared` again.

## SCSS

- Put the styles of a component in an `.scss` file beside it, and import that file in the component. Global styles go in `webApp/src/styles/global.scss`, which `webApp/index.html` loads, so that they apply before the scripts run.
- Write every style in SCSS. NEVER set a style or a CSS variable from TypeScript, such as with `setProperty` or a `style` attribute, unless its value is known only while the app runs, as for the scale in `webApp/src/components/Couplet/Couplet.tsx`.
- ALWAYS show a couplet with that component. It keeps the [two lines](../../design/DESIGN.md#the-couplet) that every couplet must have.
- `webApp/src/styles/_tokens.scss` writes the CSS variables of all colors, text styles, spaces, corners, and motion, and `webApp/src/styles/global.scss` includes it once. NEVER include its `variables` mixin anywhere else. The values come from `sharedLogic` when the app is built: `webApp/src/styles/sharedTokens.ts` passes them to SCSS as `shared:tokens`, through `webApp/vite.config.ts`. After changing them in Kotlin, run `pnpm build:shared` and restart the dev server.
- `webApp/src/styles/_reset.scss` evens out browser defaults, such as margins and the font of buttons and fields, and `webApp/src/styles/global.scss` loads it before every other rule of the app. Keep only resets there, never the look of the app, and do not repeat them in components.
- Load shared variables and mixins with `@use`, never `@import`.
- Set text with `font: var(--font-body)` or another style from `SDD/design/DESIGN.md`. Elsewhere, such as in a logo, use `rem`, `em`, or `%` for font sizes, no unit for line heights, kebab-case for classes and animations, and numbers for font weights. Take every color from a CSS variable such as `var(--color-primary)`, whose name ends with the token in `SDD/design/DESIGN.md`, and every space, size, and radius from one such as `var(--spacing-md)` or `var(--rounded-md)`.
- `webApp/src/styles/_page.scss` has the width of a page and `wide-window`, for styles of a wide window. A media query cannot read a CSS variable, so NEVER write one for the width of the window by hand.
- Write class names in full instead of `&-suffix`, and nest at most 3 levels.
- Take every duration and easing from a variable such as `var(--motion-enter)`, as in `transition: opacity var(--motion-enter)`. It is `0s` for people who prefer less motion.
- Use transitions, not keyframes, for what people can trigger again before it ends, because keyframes start over. Keep a hidden element in the page with `visibility: hidden`, and put `visibility` in the transition, as `webApp/src/components/Greeting/Greeting.scss` does. Transparency alone would leave it reachable with the keyboard.
- Put styles that react to a mouse with movement inside `@media (hover: hover) and (pointer: fine)`.
- `webApp/src/styles/global.scss` draws the focus outline of every element. NEVER draw another one.

## Icons

[Icons](../../design/DESIGN.md#icons) says which ones to use. The app has none yet, so create the `Icon` component in `webApp/src/components/` with the first one, and show every icon with it:

- It draws an `svg` with the `viewBox` of Google's web file, `0 -960 960 960`, and takes the `d` of its `path` as a prop. NEVER add a plugin or a package for icons.
- It is `1em` wide and high with `fill: currentcolor`, so that it gets the size and color of the text around it. Set `flex-shrink: 0`, so that a narrow row does not squash it.
- It has `aria-hidden="true"`, so that screen readers skip it. Give a button or link with only an icon an `aria-label` from the dictionaries, and find it by that name in a browser test.

## Older browsers

The app supports the browsers in `build.target` in `webApp/vite.config.ts`, from late 2020 on. Vite converts newer syntax for them and adds the vendor prefixes they need, so write none yourself, but it does not replace newer functions or CSS. Before using one, check that every browser there has it. `.stylelintrc.json` forbids the CSS color functions that they lack. Safari 14 has `gap` only in a grid, not in a flex layout, and lacks shorthands such as `margin-inline` and `padding-block`, which no check catches. Ask the user before raising the versions.

## Dependencies

- Keep `@google/design.md` pinned to an exact version, because its format is still alpha and can change in any release. `scripts/check-sdd.ts` runs it on `SDD/design/DESIGN.md` and fails on its warnings too.
- Pin the exact version of `@playwright/test`, because each version needs its own browser.
- Pin the pnpm version in `devEngines` in `package.json`, never in `packageManager`. Gradle runs Yarn for the Kotlin code, and Yarn refuses to run under a `packageManager` field that names pnpm. Cached Gradle output hides that failure, so test such a change in a fresh clone.
- Keep `typescript` on 6.0 until `typescript-eslint` lists a newer version in its peer dependencies. Keep it the same in both `package.json` and `webApp/package.json`.
- Keep `sass` on 1.x until the installed Vite lists 2.x in its peer dependencies.
- If pnpm reports ignored build scripts, allow or refuse the package in `pnpm-workspace.yaml`. Until then, installs fail, including in CI.
