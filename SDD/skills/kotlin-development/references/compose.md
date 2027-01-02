# Compose Multiplatform

Every rule here follows the official Compose documentation. `sharedUI/` holds the screens of the Android and desktop apps. [Where code goes](multiplatform.md#where-code-goes) says what iOS uses instead. Before using an API from the Android documentation, check that Compose Multiplatform has it in `commonMain` in the version in `gradle/libs.versions.toml`.

## Composables

- Give a composable one purpose, and split it when it gains a second.
- A composable that shows something takes `modifier: Modifier = Modifier` and passes it to its outermost element.
- Put `@Preview` on a separate `private` composable, never on one that the app uses.
- NEVER add `Boolean` parameters that switch a composable between modes. Write one for each variant, and share their parts.
- Pass only the values that a composable shows, and functions for its events. NEVER pass a `ViewModel` down to another composable.
- Accept content as a `@Composable` function parameter when the caller decides what to show.
- Take colors, text styles, and shapes from `MaterialTheme`. `ThirukkuralTheme` fills its colors from `sharedLogic/`, and `MaterialTheme.colorScheme.getStatusColor` returns the status colors that Material does not have. For the text styles in `SDD/design/DESIGN.md`, use `couplet`, or `coupletLarge` in a wide window, for each line of a couplet, `headlineSmall` for a title, `bodyLarge` for body, and `bodyMedium` for a caption, all from `MaterialTheme.typography`. Mark the language of every Tamil text, such as a couplet, a meaning, or a label, and of the English letters with `inLanguage`, so that screen readers pick the right voice.
- ALWAYS show a couplet with the `Couplet` composable. It shows the Tamil, the English letters, and the number in the chapter. The first two are each one `Text` with `autoSize` and without `softWrap`, which keeps the [two lines](../../../design/DESIGN.md#the-couplet) that every couplet must have.
- For a choice of one among a few, use `FilterChip` in a `FlowRow` with `selectableGroup`, with a check mark on the chosen one and the role `RadioButton`, as `Meanings.kt` does.
- Take every space and size from `Space`, such as `Space.Md.dp`. Material already makes its controls large enough to touch. Its shapes are `extraSmall` for `sm`, `small` for `md`, and the larger ones for `lg`.
- Space the children of a `Column` or `Row` with `Arrangement.spacedBy`. It also leaves a space for a child that is hidden while it animates, so group such a child with the element that shows it.
- Give `AnimatedVisibility` `enterTransition` and `exitTransition`, and every other animation `Motion.toSpec()`, as in `animateColorAsState(color, Motion.StateChange.toSpec())`. Without them, Compose uses its own timing.
- Put the content of a screen in a `Scaffold` or `Surface`. It gives text the right color in the dark mode, which a background modifier does not.
- Give an image or icon that has a meaning a `contentDescription` from the dictionaries, and a decorative one `null`. An icon beside its text is decorative.
- To add an [icon](../../../design/DESIGN.md#icons), download its Android file from Google, and put it in `sharedUI/src/commonMain/composeResources/drawable/` under the name that it has there. Set `android:fillColor` to `#000000` and remove `android:tint`, because a reference to an Android color crashes the app.
- Show it with `Icon(painterResource(Res.drawable.share_24px), …)`, which gives it the color of the text around it. NEVER add the `material-icons` libraries.

## State

- Keep state in the composable that uses it. Move it up to the closest shared parent only when a second one needs it.
- Use `rememberSaveable` for state that must survive when Android recreates the activity, such as text that the user typed.
- Calculate what you can from existing state. NEVER keep a second copy of it in state.
- Use a `ViewModel` when a screen loads or changes data, not for state that only the UI needs. Expose one `StateFlow` with the state of the screen, and change it only in functions of the `ViewModel`.
- Create it where the app starts, with `viewModel { KuralViewModel(createStorage()) }`. Without the function, it fails on iOS.
- Collect a flow with `collectAsStateWithLifecycle()`.
- Keep `kotlinx-coroutines-swing` in `desktopApp/`. Nothing in the code mentions it, but the coroutines of a `ViewModel` need it on desktop.

## Effects

- NEVER change state or start work directly in the body of a composable. It can run at any time, and more than once.
- Put the response to a click in its event handler, never in state that an effect watches.
- Use `LaunchedEffect` for work that starts when something appears, `DisposableEffect` for what needs cleaning up, and `rememberCoroutineScope` for UI work that an event starts, such as scrolling.
- Give an effect every value that must restart it as a key. Wrap a value that must not restart it in `rememberUpdatedState`.

## Lists

- Use `LazyColumn` or `LazyRow` for a list that can grow long, and `Column` or `Row` for a few items.
- Give each item a unique `key` from its data, such as an id, never its position.

## Screens

- Show what the user needs to know while data loads, when there is none, and when loading fails.
- Check that a screen works in a narrow phone window and a wide desktop window, with a mouse and keyboard too.
- Put a screen in a `Scaffold` with `WindowInsets.safeDrawing`, and `verticalScroll` before the padding that it returns, and then the padding of the page, as `KuralScreen.kt` does. The content then stays clear of the system bars, but scrolls behind them. NEVER use `safeContentPadding`, which adds the wide areas for system gestures to the sides.
- Choose between a narrow and a wide layout with `BoxWithConstraints` around the whole screen and `Space.WideWindow`, and pass the result down, such as a text style.

## Performance

Measure first, in a release build. For a slowness that you saw, load `SDD/skills/thirdparty/jetpack-compose-performance/SKILL.md`. Its advice on recomposition and state works on every platform, but R8 and baseline profiles are only for Android.

## Tests

Test what a screen shows and does in `sharedUI/src/jvmTest/`, with `runComposeUiTest` from `androidx.compose.ui.test.v2`, as `KuralAppTest.kt` does. These tests run only on desktop. Android shows the same components, so they find most problems there too, but not those that only Android has, such as system bars or a recreated activity. Check those on an emulator. In `commonTest`, the tests would also run as Android host tests, which fail without Robolectric.

- Show `App` with a fake `Storage` to test what a reader does. It collects a flow, so set `Dispatchers.Main` first, as `KuralAppTest.kt` does.
- Keep the content of a screen in an `internal` composable without `ThirukkuralTheme`, so that a test can show it in the light and the dark mode. Desktop tests cannot change the mode of the device.
- Find elements by the text or description that users see, taken from the dictionaries. Use `testTag` only when there is neither.
- Before checking that something is missing, check that the screen is shown.
- Test logic and colors without a screen. NEVER compare screenshots, because they differ between computers.

## Check a screen

With the `compose-hot-reload` MCP server, look at a changed screen in the desktop app instead of guessing. It shows only the desktop version, so check Android separately, and iOS too if it shows that screen.

1. Call `status`. If an app that you did not start is connected, ask the user before you click, reload, or restart it.
2. If none is connected, run `./gradlew :desktopApp:hotRunAsync`, and call `status` until it is.
3. Call `reload` once before you change any code. The first reload after a start reports success but does not show changes.
4. Change the code, call `reload`, then check the result with `take_screenshot` and `get_ui_error`. NEVER trust `reloaded: true` alone.
5. Stop the app when the task is done, but only if you started it.
