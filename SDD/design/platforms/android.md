# Android design

These rules add to the [shared design](../DESIGN.md) and win where the two differ.

- NEVER take colors from the wallpaper of the user, which Android calls dynamic color. They come only from our themes.
- Use the standard components of Material 3 and its calm motion, NEVER Material 3 Expressive with its bouncy motion and bold shapes. The couplet should get the attention, not the controls.
- Going back MUST work on every screen, with the gesture and the button. Keep the animation that Android has for it, which is an exception to our `motion` values.
- When content scrolls behind the status bar, fade it into the page color there, so that a couplet never runs into the clock and icons. The current screen does not do this yet.
- NEVER put anything to tap or drag where the system gestures start.
- For 3 to 5 main destinations, use a navigation bar at the bottom of a narrow window, and a navigation rail at the side of a wide one.
