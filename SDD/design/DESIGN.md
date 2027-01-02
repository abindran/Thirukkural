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
typography:
  couplet:
    fontFamily: Tiro Tamil
    fontSize: 20px
    lineHeight: 1.6
  couplet-large:
    fontFamily: Tiro Tamil
    fontSize: 28px
    lineHeight: 1.6
  title:
    fontFamily: Tiro Tamil
    fontSize: 24px
    lineHeight: 1.5
  body:
    fontSize: 16px
    lineHeight: 1.5
  caption:
    fontSize: 14px
    lineHeight: 1.43
spacing:
  xs: 4px
  sm: 8px
  md: 16px
  lg: 24px
  xl: 40px
  xxl: 64px
  control: 48px
  wide-window: 840px
  content-width: 896px
  focus-outline: 3px
rounded:
  sm: 4px
  md: 6px
  lg: 8px
motion:
  state-change:
    duration: 200ms
    timingFunction: cubic-bezier(0.645, 0.045, 0.355, 1)
  enter:
    duration: 300ms
    timingFunction: cubic-bezier(0.08, 0.82, 0.17, 1)
  exit:
    duration: 200ms
    timingFunction: cubic-bezier(0.78, 0.14, 0.15, 0.86)
---

# Design

This file owns every design decision for the apps, in the [DESIGN.md format](https://github.com/google-labs-code/design.md/blob/main/docs/spec.md), which `pnpm check:sdd` checks with the checker of Google. When a task needs a decision that is missing here, ask the user, then record it here before using it.

This file holds what all the apps share. What differs on one platform is in its own file. Before designing or changing a screen, read the file of every platform that shows it. Android and desktop share their screens, so those need both files. The web app has no file, because its few differences are here.

- [Android](platforms/android.md)
- [Desktop](platforms/desktop.md)
- [iOS](platforms/ios.md)

## Overview

The couplet is the most important thing on every screen. Build most of a screen from the page and text colors, and keep other colors for actions and messages. The apps look like one family, but each keeps the components and behavior that its platform is known for.

Judge every design choice against the four values of [Ant Design](https://ant.design/docs/spec/values):

- **Natural:** it behaves the way people expect and takes little effort to understand.
- **Certain:** the same thing looks and works the same everywhere, with the fewest elements that do the job.
- **Meaningful:** every element helps the reader, and attention stays on the couplet.
- **Growing:** new content and screens fit without a redesign.

## The couplet

A couplet MUST always be shown in its official form: two lines, with four words in the first and three in the second. This holds without exception, on every platform, screen, window size, and text size, and in every place that shows a couplet, such as a list, a card, a widget, or a shared image.

- NEVER let a line wrap, join the two lines, move a word to the other line, or cut off or hide a part of a line, such as with an ellipsis.
- When the lines do not fit the width, make the text of both lines smaller by the same amount, and only as much as needed. NEVER make the user scroll sideways. This is the only case where text may be smaller than its style or the text size that the user set.
- Give a couplet the whole width of the page on a phone, so that it shrinks as little as possible. NEVER put anything beside it there.
- `Kural` in `sharedLogic/` refuses a text with other numbers of words. NEVER loosen that check to make a text pass. Correct the text instead.
- Every screen that shows a couplet needs a test that it keeps its two lines in a narrow window and with large text.
- People MUST be able to select and copy a couplet, and the copy keeps its two lines.

This is about the Tamil text. An explanation or translation MUST be selectable too, but it wraps like any other text.

## Colors

`sharedLogic/src/commonMain/kotlin/org/uyil/thirukkural/colors/` makes every color, and every app reads them from there. The values above are those of the default theme, Gold. `pnpm check:sdd` fails if they differ from the code.

- NEVER write a color value anywhere else, except the original colors of a logo or illustration, and the page color that Android shows before the app starts, in the two `colors.xml` files of `androidApp/`. `pnpm check:sdd` checks that one too. [Compose](../skills/kotlin-development/references/compose.md) and the [web app](../skills/web-development/SKILL.md) each say how to use a token.
- Every screen MUST work in light and dark, and with every theme, with the same content and hierarchy in each. The mode follows the setting of the device.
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

## Typography

Couplets and titles use [Tiro Tamil](https://fonts.google.com/specimen/Tiro+Tamil) in every app, so that they look the same everywhere. All other text uses the system font, which follows the habits of each platform. NEVER add a third font. `TextRole` in `sharedLogic/src/commonMain/kotlin/org/uyil/thirukkural/typography/` holds the values above for every app, and `pnpm check:sdd` fails if they differ.

| Style | Use |
| --- | --- |
| `couplet`, `couplet-large` | A couplet, in a narrow window and in one that is at least `wide-window` wide |
| `title` | The name of a chapter or section, in any language |
| `body` | Explanations, a couplet in English letters, and most other text |
| `caption` | Supporting text, such as the number of a couplet |

- One `px` above is 1 `sp` on Android and desktop, 1 point on iOS, and 1/16 `rem` on the web. Every style MUST grow with the text size that the user set, also where the font is our own. Only a couplet stops growing when its lines fill the width, as [The couplet](#the-couplet) says. Compose has two limits: on iOS it stops at 1.8 times the normal size, and on desktop it ignores the setting.
- `body` and `caption` are for Compose and the web. On iOS, use the text styles of the system instead.
- Set text only with one of these styles, NEVER with a font, size, weight, or line height of its own. The one exception is weight 600 for strong emphasis, only in text in the system font.
- Choose heading levels by the structure of the page, not by size, and show only one `title` as the title of a page.
- Inside a page, the title of a group is `body` in weight 600, and a heading for screen readers.
- Show hierarchy with as few changes in size and color as possible.
- Use digits of equal width where numbers line up, such as in a list of couplets.
- Every style uses the regular weight, and Tiro Tamil has no bold. Make a couplet or title stand out by its size and the space around it, and NEVER let a platform create a false bold.
- NEVER make the line height of Tamil text lower than 1.4, because its letters reach far above and below the line.
- NEVER rely on the device to have a Tamil font. Android, iOS, macOS, and Windows have one, but Linux may not, and then shows empty boxes. The desktop app then uses Tiro Tamil for `body` and `caption` too. On the web, the `font-family` of other text names the Tamil fonts of the systems before Tiro Tamil, so that browsers download it only when it is needed.

## Layout

`Space` in `sharedLogic/src/commonMain/kotlin/org/uyil/thirukkural/layout/` holds the spacing values above for every app, and `pnpm check:sdd` fails if they differ. The steps come from the layout scale of [Ant Design](https://ant.design/docs/spec/layout).

- NEVER write a space, a size, or a page width as a number. One `px` above is 1 `dp` on Android and desktop, 1 point on iOS, and 1/16 `rem` on the web.
- Let the parent space its children. An element has no space of its own around it.
- The space around a group MUST be larger than the space inside it, so that what belongs together is clear.
- Center the content of a page, keep `lg` free at both sides and `xl` above and below, and make it no wider than `content-width`. A screen that starts with a button, such as Kural, has only `sm` above it, so that the couplet stays high on a phone.
- Keep content clear of the notch and the system bars, and let it scroll behind them. Every screen MUST scroll when its content does not fit, such as with large text.
- Make a difference in importance obvious, or remove it. Weakening everything else works as well as strengthening the main item.
- Reuse the same lines, colors, shapes, and spacing for related things.
- Show at most two cards side by side in a wide window, and one in a narrow one.
- Align numbers that people compare to the end of the line.
- Line up elements and text on shared edges. The lines of a couplet start at the same edge as the name of its chapter, and only the group is centered.

| Token | Use |
| --- | --- |
| `xs` | Inside a small element only, such as a tag |
| `sm` | Parts of one item, such as a title and its text, or an icon and its label |
| `md` | Items in a group, and paragraphs |
| `lg` | The sides of a page, and the padding inside a card |
| `xl` | Groups on a page |
| `xxl` | Large sections of a page |
| `control` | The least height of anything that the user taps, and the least width if it has only an icon |
| `wide-window` | The window width from which a layout uses its wide form, on every device |
| `content-width` | The widest that the content of a page may be |
| `focus-outline` | The thickness of the outline around the element that has the keyboard focus, and its distance from it |

- Set `control` as a minimum, so that the element can grow with its text.
- Choose a layout by the width of the window, NEVER by the kind of device.
- Use extra width for margins or a second column, NEVER for longer lines of text or larger controls.
- Everything that works by touch or mouse MUST also work with a keyboard, and show where the focus is. The web app draws the outline in `primary` around every element. Android and desktop keep the one of Material, and iOS its own. NEVER remove it.

## Elevation & Depth

- Use a shadow only to show that an element sits above another, such as a dialog or a menu. Content on the page, such as a card, has a `border` outline instead.
- Android and desktop use the shadows of Material for those elements, and iOS those of its system. The web app has no shadow yet. Ask the user for its values when the first element needs one, and share them like the other values.
- In the dark mode a shadow barely shows, so give such an element the `surface` background, which is lighter than the page.

## Shapes

`Corner` in the same folder holds the `rounded` values above, which `pnpm check:sdd` checks too. They are the same number of `dp`, points, and CSS pixels.

- NEVER write a radius as a number, except 50% for a circle.
- Round all four corners of an element, unless one side touches the edge of the screen or another element.
- Give an element inside another the same radius or a smaller one.
- Android and desktop keep the fully round buttons of Material, and iOS the shapes of its system controls. The web app uses `md`.

| Token | Use |
| --- | --- |
| `sm` | Small elements, such as a tag |
| `md` | Controls, such as a button or a field |
| `lg` | Containers, such as a card or a dialog |

## Motion

`Motion` in `sharedLogic/src/commonMain/kotlin/org/uyil/thirukkural/motion/` holds the `motion` values above, which `pnpm check:sdd` checks too. They come from Ant Design. NEVER write a duration or an easing by hand. On iOS, keep the animations of the system for what it animates itself.

- Animate only to keep context, explain a change, or give feedback. Nothing moves on its own or loops, except a sign of progress. NEVER animate the text of a couplet while someone reads it.
- NEVER animate an action that people repeat constantly, such as going to the next couplet with the keyboard. Show its result at once.
- Animate only opacity, scale, position, and colors, and on the web also `filter`, `box-shadow`, and `visibility`. Other properties can make a screen stutter.
- NEVER grow an element from nothing. Start it at 95% of its size and fade it in.
- An animation MUST be able to turn around before it ends, without starting over, when people change their mind.
- When several elements leave, they leave together.
- Open a popup, such as a menu, from the control that opened it, and close it back toward that control.
- Give feedback to a mouse on hover, but NEVER move an element then, because a tap on a touch screen also triggers it.
- Follow the setting of people who prefer less motion. The web app, and Compose on Android and iOS, turn these animations off by themselves. A SwiftUI screen MUST check the setting for animations of our own. A desktop app cannot read it yet. Everything MUST still work and make sense without motion.

| Token | Use |
| --- | --- |
| `state-change` | An element that changes in place, such as a button that is pressed |
| `enter` | An element that appears |
| `exit` | The same element when it leaves, which is faster |

## Voice & Content Strategy

These rules are for the text of the apps in every language, not for couplets and their explanations.

- Write from the reader's point of view: what they can see, learn, or do. Put the most important information first.
- Be concise, direct, friendly, and respectful. Use familiar words, and leave out what the reader already knows.
- Use one word for each thing. In every language, a couplet is called குறள், in Tamil letters, and never "couplet", "verse", or "poem". Give a link the same name as the screen it opens.
- NEVER mix Tamil and another language in one label. A label with குறள் is entirely in Tamil, such as இன்றைய குறள், or has only numbers beside it, in every language of the app.
- Use sentence case in English. NEVER write whole words in capitals, except abbreviations.
- Write numbers as digits, such as "குறள் 1 / 1330". Leave out the final period in titles and labels that stand alone.
- Avoid exclamation marks and absolute claims, such as "best".
- NEVER mix "my" and "your" for the same person in one sentence.
- In an error, say what happened and how to fix it, without blaming the reader.

## Components

Every component follows these principles:

- **Make it direct:** let people act on the thing itself, where it is.
- **Stay on the screen:** show small details in place instead of on a new screen or in a dialog. Content worth sharing still gets its own screen.
- **Keep it lightweight:** keep actions close to what they affect, and make the area that reacts to a tap larger than a small target looks.
- **Provide an invitation:** show what reacts to a tap and what will happen. NEVER reveal an action on hover only, because touch and keyboard users cannot find it.
- **Show the change:** when the screen changes, show what was added, removed, or moved.
- **React immediately:** respond visibly to every action, and show progress when the result takes time.

These rules hold for vibration and sharing:

- NEVER let a phone vibrate while someone reads, such as when they go to the next couplet. Use at most one light effect of the system for a deliberate action, such as saving.
- Share through the share sheet of the system on Android and iOS. Ask the user how the desktop and web apps share before building it there.

### Navigation

- Use the kind of navigation that each platform is known for, with the same destinations, names, and order in every app, and choose its form by the width of the window. Ask the user which destinations there are before building it.
- Mark the current destination with a visible sign besides color, and tell screen readers too.
- Make every screen show what it is and where it belongs, because people can arrive from a search or a shared link.

### Buttons

| Level | Use |
| --- | --- |
| Primary | The main action, filled with `primary` |
| Default | Any other action, with an outline. Use it when unsure |
| Text | A minor action, with no outline or fill |

- Start the label with a verb that says what will happen, such as "Go back to reading". The only exceptions are "Next" and "Previous", which everyone knows, and the name of what the button opens, such as இன்றைய குறள்.
- Place buttons in the order of importance, with `sm` between them.
- Use at most one icon in a button. A button with only an icon also needs a name for screen readers, and a tooltip where there is a mouse.
- On the web, use a link to open a page and a button to do something, even when they look the same.

### Icons

Android, desktop, and the web use [Material Symbols](https://fonts.google.com/icons) in the outlined style, because it matches the Material controls on Android and desktop. iOS uses [its own set](platforms/ios.md#controls). NEVER mix in an icon from another set. If the set has no fitting icon, use text or ask the user.

- NEVER let an icon carry a meaning alone. Put text beside it, or give its button a name for screen readers.
- Use an icon only where it helps people find something faster. Text comes first.
- Give an icon the color of the text beside it. On the web and iOS, it also has the size of that text and grows with it. On Android and desktop, keep the size that Material gives it.
- Give an action or a destination an icon in every app or in none. Only the drawing differs between the sets.
- Use the filled version only for the current destination in a navigation bar or rail, together with its label.
- Copy only the icons that an app uses into the repository. NEVER add an icon package or an icon font.

### Illustrations

Every illustration is a kolam, a Tamil drawing of lines around dots, because it is calm and belongs to the world of the text. The apps have none yet. Before making one, read [Draw an illustration](illustrations.md).

- Use one only on a screen that has nothing else to show, such as an empty list, a page that was not found, or a welcome. Put a short text below it that says what to do next, and a button if there is something to do.
- NEVER show one on a screen with a couplet, as a background, or to fill space. Errors and warnings get an [icon](#icons) instead.
- Show at most one on a screen, in `primary` and no other color. It does not move.
- Ask the user for its size before adding the first one, and add that to `Space`.
- Keep it to lines and dots. NEVER add people, lamps, flowers, gods, or religious signs, because the couplets are for everyone.
- NEVER use an illustration from a collection or an image generator, or a portrait of Thiruvalluvar, whose rights are unclear.

## Do's and Don'ts

- Do emphasize at most one primary action on each screen, and none when people have to make a careful choice.
- Don't let anything on a screen compete with the couplet, such as a stronger color or larger text.
- Don't add a size, color, or spacing step when an existing one works.
- Don't put a small label above a heading, or number sections for decoration. A line that says where the content belongs, such as the part and section above a chapter, is fine.
- Don't use gradient text, glows, or glass effects of our own. The glass of the system controls on iOS is fine.
- Don't put a colored stripe along one side of a card, or a card inside another card.
- Don't build a screen from identical cards that each hold an icon, a heading, and a text.
- Don't make an app look like an admin dashboard. Ant Design was made for those, but these apps were not.
