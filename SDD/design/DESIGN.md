---
version: alpha
name: Thirukkural
description: A calm reader for classical Tamil couplets, with warm page colors, a choice of brand colors, and light and dark modes.
colors:
  light:
    background: '#fbf7f0'
    surface: '#fffdf9'
    text: '#241c15'
    text-secondary: '#5f5347'
    border: '#dcd2c4'
    primary: '#874d00'
    on-primary: '#ffffff'
    primary-background: '#fffbe6'
    success: '#237804'
    on-success: '#ffffff'
    success-text: '#135200'
    success-background: '#f6ffed'
    warning: '#ad4e00'
    on-warning: '#ffffff'
    warning-text: '#873800'
    warning-background: '#fff7e6'
    error: '#b32430'
    on-error: '#ffffff'
    error-text: '#8c1523'
    error-background: '#fff2f0'
    info: '#0958d9'
    on-info: '#ffffff'
    info-text: '#003eb3'
    info-background: '#e6f4ff'
  dark:
    background: '#14100c'
    surface: '#1e1915'
    text: '#ede3d6'
    text-secondary: '#b5a899'
    border: '#4a4037'
    primary: '#d89614'
    on-primary: '#000000'
    primary-background: '#2b2111'
    success: '#49aa19'
    on-success: '#000000'
    success-text: '#6abe39'
    success-background: '#162312'
    warning: '#d87a16'
    on-warning: '#000000'
    warning-text: '#e89a3c'
    warning-background: '#2b1d11'
    error: '#e86e6b'
    on-error: '#000000'
    error-text: '#f39c97'
    error-background: '#2c1618'
    info: '#3c89e8'
    on-info: '#000000'
    info-text: '#65a9f3'
    info-background: '#111a2c'
---

# Design

This file owns every design decision for the apps, in the [DESIGN.md format](https://github.com/google-labs-code/design.md/blob/main/docs/spec.md). When a task needs a decision that is missing here, ask the user, then record it here before using it.

## Overview

The couplet is the most important thing on every screen. Build most of a screen from the page and text colors, and keep other colors for actions and messages. The apps look like one family, but each keeps the components and behavior that its platform is known for.

## Colors

`sharedLogic/src/commonMain/kotlin/org/uyil/thirukkural/colors/` makes every color, and every app reads them from there. The values above are those of the default theme, Gold. `pnpm check:sdd` fails if they differ from the code.

- NEVER write a color value anywhere else, except the original colors of a logo or illustration, and the page color that Android shows before the app starts, in the two `colors.xml` files of `androidApp/`. `pnpm check:sdd` checks that one too. [Compose](../skills/kotlin-development/references/compose.md) and the [web app](../skills/web-development/SKILL.md) each say how to use a token.
- Every screen MUST work in light and dark, and with every theme. The mode follows the setting of the device.
- NEVER use pure white or pure black for a page or for text, except for a label on a filled color.
- NEVER show a state by color alone. Every status message also has an icon and text, because a theme can look like a status: the green theme looks like success.

| Token | Use |
| --- | --- |
| `background`, `surface` | The page, and an area on it or above it, such as a card or dialog |
| `text`, `text-secondary` | Couplets, explanations, and titles, and supporting text |
| `border` | Decorative outlines and dividers. It is too faint to be the only sign of a control |
| `primary` | Key actions, links, and the current selection |
| `primary-background` | A soft background for a selected item, with `text` on it |
| `success`, `warning`, `error`, `info` | Only these meanings, everywhere |

`primary` and the four status colors each have a label color, such as `on-primary`, for text and icons on them. Each status color also has a text color, such as `success-text`, for its messages, and a soft background, such as `success-background`, to put them on.

### Themes

A theme changes only `primary`, `on-primary`, and `primary-background`, so it can never make a couplet hard to read. Every app uses Gold now. Ask the user how a theme is chosen before adding a way to do it. `ColorTheme` lists the 12 themes, which are the base colors of [Ant Design](https://ant.design/docs/spec/colors). Each needs only that one color. The code makes 10 shades for each mode from it, the way Ant Design does, and picks the first ones that are readable:

- 7:1 contrast for couplets, explanations, titles, and status messages.
- 4.5:1 for all other text, labels, and the filled colors on the page.

The tests check both for every theme and mode. NEVER lower a limit to make a new color pass.

Warnings use orange, not the gold that Ant Design uses, because gold is the default theme.
