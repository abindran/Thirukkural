---
name: translations
description: Defines where the text that users see lives and how every app reads it, for Android, iOS, desktop, and web. ALWAYS load before adding, changing, or translating visible text in any app, before changing a couplet, its English letters, or its meanings, before adding a language, before writing any string in Kotlin or Swift code, before fixing an i18n-check or i18n-app-check error, and before adding a No I18N comment.
---

## Where text lives

Every app takes its text from `sharedLogic/`, so that each text is translated once:

- `sharedLogic/src/commonMain/i18n/` has one JSON file for each language, such as `sharedLogic/src/commonMain/i18n/en.json`. NEVER write a text into Kotlin code.
- `Language.kt` in `sharedLogic/src/commonMain/kotlin/org/uyil/thirukkural/i18n/` lists the languages.
- `Dictionary.kt` there declares every text, and `getDictionary()` returns the texts of a language. It extends one interface for each feature, such as `KuralDictionary.kt`, because detekt limits the size of an interface.
- `TextDictionary.kt` there reads each text by its name, and puts the values into it.
- The `generateTranslations` task turns the JSON files into Kotlin, as `generateTexts` does for the couplets. The build stops if a language does not have the same texts and values as English.

Only text that the system reads before the app's code runs stays in platform files. That is only the app name: in `androidApp/src/main/res/values/strings.xml`, in `iosApp/Configuration/Config.xcconfig`, and as the title in `webApp/index.html`. Keep all three equal to `appName`. NEVER put other text in Android string resources, Compose string resources, or a TypeScript dictionary.

The couplets, their English letters, and their meanings are content, not interface text. They are JSON files in `sharedLogic/src/commonMain/texts/`, NEVER part of `Dictionary`. Separate the words of a couplet with one space, and follow [its official form](../../design/DESIGN.md#the-couplet).

## The couplets and their meanings

The user chose these meanings, in the order in which every app offers them:

1. English: W. H. Drew and John Lazarus, the prose of 1885. Lazarus revised the couplets of Drew, 1 to 630, and translated the others himself.
2. Tamil: Mu. Karunanidhi, from his book திருக்குறள் கலைஞர் உரை. Project Madurai 612 has its text.
3. Tamil: Manakkudavar, without the notes of a modern editor. The apps do not have his text yet. The edition of 1925, Project Madurai 650, has it for 1,297 couplets, and prints the text of Parimelazhagar for the other 33. NEVER show that as his.
4. Tamil: Solomon Pappaiah. His text is under copyright. The user has permission to use it, as they said on 2 January 2027. For now, his text is that of thirukkural.gokulnath.com, which the public datasets copied, with damaged letters repaired. Before a release, replace ten texts from his printed book, because every source on the internet has a wrong one: 404 has that of 405, 1274, 1296, and 1300 those of Mu. Karunanidhi, and 230, 1210, 1212, 1213, 1266, and 1319 those of Mu. Varadarajan.
5. Tamil: Mu. Varadarajan, from his book திருக்குறள் தெளிவுரை. His text is under copyright until the end of 2034. The user has permission to use it, as they said on 2 January 2027. It follows the edition of 1969, whose scan is on Wikimedia Commons and whose typed text is on Tamil Wikisource, with mistakes of typing and printing repaired. NEVER replace it with the text of the public datasets, which has other words in many places and the wrong end in 477.

The couplets follow the edition of R. Seenivasan from 1997, with the corrections from its printed pages and other editions that the user accepted on 2 January 2027.

- Each meaning has its own file, which gives the text of each couplet after its number. `sharedLogic/src/commonMain/texts/couplets.json` has the parts, each with its sections, and each of those with its chapters. A chapter has its name and its ten couplets, whose two lines are two texts.
- The user chose the nine sections of Parimelazhagar, because most editions follow him, and இன்பத்துப்பால் as the name of the third part, as in the edition of the couplets. NEVER mix in sections of other commentators, such as அமைச்சியல்.
- The `generateTexts` task of `sharedLogic/` turns each file into a Kotlin list, named after the file, so the apps read no files. It runs by itself before the code compiles, and stops if a couplet has no text. `gradle/build-logic/src/main/kotlin/org/uyil/thirukkural/texts/GenerateTexts.kt` holds it. NEVER edit what it writes to `build/`.
- The order of `Meaning` is the order in the apps. To add a meaning, add its JSON file, its entries in `Meaning.kt`, and its `meaningName` and `meaningAuthors` in every language.
- `sharedLogic/src/commonMain/texts/transliterations.json` has the two lines of each couplet in English letters. [Couplets in English letters](#couplets-in-english-letters) says how to spell them.
- NEVER add another text before its rights are clear and the user agrees. The license of a dataset does not cover the texts of other authors in it.
- NEVER change the words of a couplet or a meaning by yourself. The texts on the internet, also those on Tamil Wikisource and in the public datasets, mostly copy each other, so their agreement proves nothing. Compare with the scan of a printed book, and show the user each correction.

## Couplets in English letters

They help people who cannot read Tamil letters to say a couplet aloud. The user approved the spelling of couplet 1, `Agara mudhala ezhuththellaam aadhi / Bagavan mudhatre ulagu`, and the rules below follow from it. They are spelled from our own Tamil text. NEVER copy them from another source. After changing a couplet, change its English letters too.

- Keep the words and lines of the Tamil. Only the first letter of each line is a capital, and no letter has a mark.
- **Vowels:** அ `a`, ஆ `aa`, இ `i`, ஈ `ee`, உ `u`, ஊ `oo`, எ and ஏ `e`, ஐ `ai`, ஒ and ஓ `o`, ஔ `au`. Put a hyphen before a vowel letter inside a word, as in `yaan-enadhu` and `thozhaa-ar`.
- **Hard letters** depend on their place. A letter counts as first in its word unless the word before ends with the same letter or its nasal:

  | Letter | First in a word, doubled, or after ட் or ற் | After a nasal | Elsewhere |
  | --- | --- | --- | --- |
  | க | `k`, `kk` | `g`, and ங்க is `ng` | `g`, but `k` after ஃ |
  | ச | `s`, but `chch` when doubled and `ch` after ட் or ற் | `j` | `s` |
  | ட | `tt` | `d` | `d` |
  | த | `th`, `thth` | `dh` | `dh` |
  | ப | `p`, `pp` | `b` | `b` |
  | ற | `tr` when doubled | `dr` | `r` |

- **Other letters:** ங `ng`, ஞ `ny`, but `n` without a vowel, ண, ந, and ன `n`, ம `m`, ய `y`, ர `r`, ல and ள `l`, வ `v`, ழ `zh`, ஃ `h`.
- **Words from Sanskrit** that people begin with a soft sound keep it, and the user approved these: `Bagavan`, `dhaanam`, `dheyvam`, `dhevar`, `dheyam`, `boodham`, `dhandam`, `baakkiyam`, and `gunam`.

`TransliterationTest` checks that every couplet keeps its words and that a word has the same letters everywhere. It cannot tell whether a spelling follows these rules.

## Add or change a text

1. Add it to `Dictionary` with KDoc that tells a translator where it appears, and to `TextDictionary`. Name it after the screen or feature first, such as `kuralNext`.
2. Write a whole sentence. If it has values, make it a function with a parameter for each, such as `kuralNumber(number)`, and name the place of each in the text, as in `குறள் {number} / {count}`. NEVER join translated pieces in an app, because the word order differs between languages.
3. Add it to the JSON file of every language, under the same name. Ask the user for a translation that you are not sure of.
4. Add it to `DictionaryTest`.
5. Read it with `getDictionary()`, in Kotlin and in TypeScript alike. For TypeScript, run `pnpm build:shared` first.

## Add a language

1. Add it to `Language` with its BCP 47 code.
2. Create its JSON file, named after that code, with every text in `sharedLogic/src/commonMain/i18n/en.json`.
3. Ask the user how an app picks the language, if that is not decided yet. Every app uses English now, and `webApp/index.html` has `lang="en"`.

## Checks

`pnpm lint` runs both checks for hardcoded text:

- **Kotlin and Swift:** the `i18n-app-check` in `scripts/i18n-app-check.ts`, which `pnpm check:i18n-app` runs alone. It reports every string that has a letter, except a hex color such as `#874d00`, even one that users never see, such as an error message or a property name. It skips only tests.
- **Web:** the `i18n-check` ESLint rule in `scripts/i18n-check.ts` covers `webApp/src/`. It ignores `Error` messages, and can miss a single lowercase word in plain code.

Neither reads XML, `.plist`, or HTML files.

For a string that users never see, or that must not be translated, such as a brand name, put a `No I18N` comment on the same line, or alone on the line above. Write it as `// No I18N` in code and `{/* No I18N */}` in markup. An unused one is an error. NEVER exclude text that users read only to make a check pass.
