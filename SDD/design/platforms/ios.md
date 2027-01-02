# iOS design

These rules add to the [shared design](../DESIGN.md) and win where the two differ. Screens are built in SwiftUI, as [Where code goes](../../skills/kotlin-development/references/multiplatform.md#where-code-goes) says, so that iOS draws its own controls.

## Liquid Glass

Liquid Glass is the see-through material that iOS 26 and later give to bars, menus, sheets, and controls.

- Let it appear only where iOS puts it. NEVER put it on or behind a couplet, an explanation, a card, or a page.
- NEVER give a system bar a background of our own, because it covers the glass.
- NEVER imitate it, in SwiftUI or in Compose. Compose cannot draw the real one.

## Controls

- Use the tab bar, back button, switches, and sheets of the system, NEVER copies drawn by us.
- Use `primary` only for the selected tab and for one main action on a screen.
- Swiping back MUST work on every screen.
- Take icons from SF Symbols. NEVER use them in the other apps, because Apple allows them only on its own systems.

## Accessibility

- Couplets and titles do not follow the Bold Text setting, because Tiro Tamil has no bold. All other text MUST follow it.
- Check every screen with Reduce Transparency, with Increase Contrast, and with the largest text size, because glass, colors, and the layout change with them.
