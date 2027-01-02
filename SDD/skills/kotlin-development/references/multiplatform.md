# Kotlin Multiplatform

Every rule here follows the official Kotlin documentation. `sharedLogic/` runs on Android, iOS, the JVM, and JavaScript, and `sharedViewModels/` and `sharedUI/` on the first three.

## Where code goes

The apps share their logic and design values, not every screen:

| App | Screens | Shared Kotlin it uses |
| --- | --- | --- |
| Android | Compose with Material 3, in `sharedUI/` | Logic and `ViewModel` classes |
| Desktop | The same components, with layouts for large windows | Logic and `ViewModel` classes |
| iOS | SwiftUI, in `iosApp/` | Logic and `ViewModel` classes |
| Web | React, in `webApp/` | Logic only |

- Put logic in `sharedLogic/`, and only what starts an app or needs its platform in `androidApp/` and `desktopApp/`.
- Put every rule about the content or the user's data in `sharedLogic/`, such as how search or favorites work. A `ViewModel` only turns it into the state of a screen. The web app has no `ViewModel`, so a rule in one would have to be written again in React.
- Put every `ViewModel` and the state of its screen in `sharedViewModels/`, NEVER in `sharedLogic/` or `sharedUI/`, so that SwiftUI screens do not depend on Compose screens.
- Save what a reader chose through `Storage` in `sharedLogic/`, which each platform keeps in its own way. The web has none yet. A storage that fails MUST return `null` instead of throwing, so that people can still read.
- Share design values that several apps need, such as colors, from `sharedLogic/`. Each app builds its own components from them.
- ALWAYS ask the user before showing a Compose screen in the iOS app. It is an exception for a screen that is costly to build twice. The `App` screen is still one: replace it with the first SwiftUI screen, and add no others like it.
- Write code in `commonMain` first. Move to a platform source set only the smallest part that needs a platform API.
- NEVER import `java.*`, `javax.*`, `android.*`, or `platform.*` in `commonMain`.
- When two targets need the same platform code, use the source set that they already share, such as `iosMain`, instead of copying it.
- NEVER add a class that only passes calls on, such as a use case that only calls a repository.

## Platform APIs

Take the first of these that works:

1. A multiplatform library that is already a dependency.
2. An interface in `commonMain`, with an `expect` function that returns it, as in `Platform.kt`. Tests can then use a fake. If one platform needs something to create it, such as the `Context` of Android, write a plain function in each platform source set instead, as `createStorage` does, and call it where the app starts.
3. An `expect` function or property, for a single simple value.

NEVER use an `expect` class where an interface is enough. They are still in beta, and the compiler warns about them, which fails the build here.

## Dependencies

- Add a library to `commonMain` only if it supports every target of that module. Check its documentation first.
- Put the version in `gradle/libs.versions.toml`, and add the library to the narrowest source set that needs it.
- Use `api` only when the public API of the module shows types of the library.

## Coroutines and errors

- Return one result from a `suspend` function, and values that change over time as a `Flow`. Make each `suspend` function safe to call from the main thread.
- Pass a dispatcher in as a parameter instead of writing `Dispatchers.Default` inside a class, so that tests can replace it. NEVER use `GlobalScope`.
- Expose `StateFlow` and `List`, never `MutableStateFlow` or `MutableList`.
- Catch the specific exceptions that you can handle. NEVER swallow `CancellationException`, or an error that the user needs to know about.

## Code that Swift and JavaScript call

- Keep the public API small, with simple types. Everything `public` in `sharedUI/` becomes part of the iOS framework.
- Swift reads a `ViewModel` through [Swift export](https://kotlinlang.org/docs/native-swift-export.html), connected directly to Xcode, not as a Swift package. Set it up with the first SwiftUI screen, in place of the `SharedUI` framework, because one app cannot use both. It is in beta, so if it fails there, tell the user before choosing anything else.
- Add `@Throws` to a function that Swift calls and that can fail. Without it, an exception in a function that is not `suspend` crashes the iOS app.
- Add `@JsExport` to what the web app needs, and nothing else. Then run `pnpm build:shared` and check the generated types.

## Tests

- Test shared logic, and each `ViewModel`, in the `commonTest` of its module, with `kotlin.test` only. Those tests run on every target of the module.
- Start the name of a test that proves an acceptance criterion with its id, as in `kural1FindsACouplet`, and keep it within the 30 characters that detekt allows.
- Test screens as [Compose tests](compose.md#tests) says.
- Test an `actual` declaration in the test source set of its platform.
- Test with a fake of the interface, not with the real platform.
