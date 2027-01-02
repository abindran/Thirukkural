---
name: translations
description: Defines where the text that users see lives and how every app reads it, for Android, iOS, desktop, and web. ALWAYS load before adding, changing, or translating visible text in any app, before adding a language, before writing any string in Kotlin or Swift code, before fixing an i18n-check or i18n-app-check error, and before adding a No I18N comment.
---

## Where text lives

Every app takes its text from `sharedLogic/src/commonMain/kotlin/org/uyil/thirukkural/i18n/`, so that each text is translated once:

- `Language.kt` lists the languages.
- `Dictionary.kt` declares every text, and `getDictionary()` returns the texts of a language.
- Each language has one object that implements `Dictionary`, such as `EnglishDictionary.kt`. A missing translation does not compile.

Only text that the system reads before the app's code runs stays in platform files. That is only the app name: in `androidApp/src/main/res/values/strings.xml`, in `iosApp/Configuration/Config.xcconfig`, and as the title in `webApp/index.html`. Keep all three equal to `appName`. NEVER put other text in Android string resources, Compose string resources, or a TypeScript dictionary.

The kurals and their explanations are content, not interface text. Put them in `sharedLogic/src/commonMain/kotlin/org/uyil/thirukkural/kurals/`, NEVER in `Dictionary`. Separate the words of a kural with one space, four in the first line and three in the second. `Kural` refuses anything else. Mark a kural in the code with `No I18N`, because it is never translated.

## Add or change a text

1. Add it to `Dictionary` with KDoc that tells a translator where it appears. Name it after the screen or feature first, such as `greetingButton`.
2. Write a whole sentence. If it has values, make it a function with a parameter for each, such as `greetingHello(name)`. NEVER join translated pieces in an app, because the word order differs between languages.
3. Implement it in every language. Ask the user for a translation that you are not sure of.
4. Add it to `DictionaryTest`.
5. Read it with `getDictionary()`, in Kotlin and in TypeScript alike. For TypeScript, run `pnpm build:shared` first.

## Add a language

1. Add it to `Language` with its BCP 47 code. `getDictionary()` then does not compile until it returns a dictionary for it.
2. Create its dictionary object.
3. Ask the user how an app picks the language, if that is not decided yet. Every app uses English now, and `webApp/index.html` has `lang="en"`.

## Checks

`pnpm lint` runs both checks for hardcoded text:

- **Kotlin and Swift:** the `i18n-app-check` in `scripts/i18n-app-check.ts`, which `pnpm check:i18n-app` runs alone. It reports every string that has a letter, except a hex color such as `#874d00`, even one that users never see, such as an error message or a property name. It skips only tests and the dictionaries.
- **Web:** the `i18n-check` ESLint rule in `scripts/i18n-check.ts` covers `webApp/src/`. It ignores `Error` messages, and can miss a single lowercase word in plain code.

Neither reads XML, `.plist`, or HTML files.

For a string that users never see, or that must not be translated, such as a brand name, put a `No I18N` comment on the same line, or alone on the line above. Write it as `// No I18N` in code and `{/* No I18N */}` in markup. An unused one is an error. NEVER exclude text that users read only to make a check pass.
