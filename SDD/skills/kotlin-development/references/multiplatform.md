# Kotlin Multiplatform

Every rule here follows the official Kotlin documentation. `sharedLogic/` runs on Android, iOS, the JVM, and JavaScript, and `sharedUI/` on the first three.

## Keep it simple

- Before writing a class or function, look for one in `sharedLogic/` and `sharedUI/` that already does it, and use or extend that. NEVER leave two that do the same.
- NEVER add a layer, interface, or wrapper for a need that does not exist yet, such as a use case class that only calls a repository.
- NEVER add a dependency for something that the standard library or a few lines of code can do. Ask the user before adding one.
- Delete code that your change leaves unused.

## Where code goes

- Put logic in `sharedLogic/`, screens in `sharedUI/`, and only what starts an app or needs its platform in `androidApp/`, `desktopApp/`, and `iosApp/`. The web app has its own screens, so it can use only what is in `sharedLogic/`.
- Write code in `commonMain` first. Move to a platform source set only the smallest part that needs a platform API.
- NEVER import `java.*`, `javax.*`, `android.*`, or `platform.*` in `commonMain`.
- When two targets need the same platform code, use the source set that they already share, such as `iosMain`, instead of copying it.

## Platform APIs

Take the first of these that works:

1. A multiplatform library that is already a dependency.
2. An interface in `commonMain`, with an `expect` function that returns it, as in `Platform.kt`. Tests can then use a fake.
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
- Add `@Throws` to a function that Swift calls and that can fail. Without it, an exception in a function that is not `suspend` crashes the iOS app.
- Add `@JsExport` to what the web app needs, and nothing else. Then run `pnpm build:shared` and check the generated types.

## Tests

- Test shared logic in `commonTest`, with `kotlin.test` only. Those tests run on every target.
- Test an `actual` declaration in the test source set of its platform.
- Test with a fake of the interface, not with the real platform.
