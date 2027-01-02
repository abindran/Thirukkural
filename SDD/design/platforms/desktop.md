# Desktop design

These rules are for macOS, Windows, and Linux. They add to the [shared design](../DESIGN.md) and win where the two differ. The look is Material, as on [Android](android.md): the same components, the same calm motion, and only our colors. What makes the app feel at home on a computer is how it behaves.

The app has only a plain window with a menu bar now, on Windows and Linux too. Follow each rule when you build the part that it describes.

## Window

- Open the window at a size that suits reading, and let the user resize it. NEVER let it get so small that a couplet has to shrink at the default text size.
- Open it again with the size, position, and maximized state that it had.
- Use the title bar of the system, and no icon in the system tray.
- Show a scroll bar at the edge of the window when the content does not fit. NEVER let it cover text.

## Commands

- Put every command in a menu: in the menu bar at the top of the screen on macOS, and behind one menu button in the window on Windows and Linux.
- Give common commands the shortcut that people know, such as copy, find, settings, and close, with ⌘ on macOS and Ctrl elsewhere. NEVER give a known shortcut another meaning. The right arrow key goes to the next couplet, and the left one to the previous.
- Offer copy and a few other fitting actions on a right click. Each of them MUST also be available elsewhere.

## Controls

- A row in a menu may be lower than `control`. Every other control keeps that minimum.
- Show the normal arrow over controls, and the hand only over links to the web. On Windows, show the arrow there too.
- Use a dialog only when the user has to decide something before going on. Esc closes it. The main button comes last on macOS and first on Windows, an exception to the order in [Buttons](../DESIGN.md#buttons). Ask the user about Linux before building the first dialog.

## Accessibility

- The settings of the app MUST have a text size, because Compose ignores the one of the system on a computer.
- Screen readers do not work on Linux, because Compose does not support them there. The user accepts this for now. Say so where people download the app.
