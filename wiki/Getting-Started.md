# Getting Started

These steps are for macOS and need [Homebrew](https://brew.sh).

## 1. Install the tools

| Tool                                                   | Needed for                                                         |
| ------------------------------------------------------ | ------------------------------------------------------------------ |
| [Android Studio](https://developer.android.com/studio) | The Android app, and the Android SDK that every Gradle build needs |
| [Xcode](https://developer.apple.com/xcode/)            | The iOS app                                                        |
| A JDK                                                  | Running Gradle from a terminal                                     |
| fnm and pnpm                                           | The web app, and the check that runs before each commit            |
| [Chrome](https://www.google.com/chrome/)               | The Kotlin web tests                                               |

Gradle runs on JDK 21 and downloads it if it is missing, but it needs some JDK to start. To install the same one:

```sh
brew install --cask zulu@21
```

Install fnm, which switches to the Node.js version this project uses. Run this command, then **open a new terminal**:

```sh
brew install fnm && echo 'eval "$(fnm env --use-on-cd --shell zsh)"' >> ~/.zshrc
```

Install pnpm, then open a new terminal again:

```sh
curl -fsSL https://get.pnpm.io/install.sh | sh -
```

## 2. Get the code

```sh
git clone https://github.com/abindran/Thirukkural.git
cd Thirukkural
fnm install
fnm use
pnpm install
```

fnm reads the Node.js version from `.node-version`. `pnpm install` also turns on the pre-commit hook. Do not use npm or yarn to install packages here, because they ignore the pnpm lockfile.

Install the browser that the tests of the web app use. Run this again after Playwright is updated:

```sh
pnpm --filter webApp exec playwright install --only-shell chromium
```

Open the folder in Android Studio once. It finds the Android SDK and saves its location for Gradle.

## 3. Run an app

| App                            | Command                                                                                                            |
| ------------------------------ | ------------------------------------------------------------------------------------------------------------------ |
| Android                        | `./gradlew :androidApp:assembleDebug` builds it. To run it, use the **androidApp** configuration in Android Studio |
| iOS                            | Open `iosApp/iosApp.xcodeproj` in Xcode and run it. Xcode builds the Kotlin code by itself                         |
| Desktop                        | `./gradlew :desktopApp:run`                                                                                        |
| Desktop, reloading as you edit | `./gradlew :desktopApp:hotRun --auto`                                                                              |
| Web                            | `pnpm start`, then open <http://localhost:8080>                                                                    |

To run the iOS app on a real device, set `TEAM_ID` in `iosApp/Configuration/Config.xcconfig` to your Apple developer team.

## Commands

| Command             | What it does                                                                                       |
| ------------------- | -------------------------------------------------------------------------------------------------- |
| `pnpm start`        | Builds the shared Kotlin code for the web, then starts the web app                                 |
| `pnpm build`        | Builds the shared Kotlin code for the web, then the web app                                        |
| `pnpm build:shared` | Builds only the shared Kotlin code for the web                                                     |
| `pnpm lint`         | Checks formatting, code, styles, Android resources, hardcoded text, the agent rules, and this wiki |
| `pnpm lint:fix`     | Fixes what it can, then reports the rest                                                           |
| `pnpm lint:swift`   | Checks only the format and style of the Swift code. Needs Xcode                                    |
| `pnpm check:types`  | Checks the TypeScript types, and compiles the Kotlin code of every app with warnings as errors     |
| `pnpm check:swift`  | Builds the iOS app with warnings as errors, and finds unused Swift code. Needs Xcode               |
| `pnpm check:sdd`    | Checks only the agent rules, the skills, and this wiki                                             |
| `pnpm test`         | Runs all the tests                                                                                 |
| `pnpm test:scripts` | Tests only the project scripts                                                                     |
| `pnpm test:web`     | Tests only the web app                                                                             |
| `pnpm test:kotlin`  | Tests only the Kotlin code, on every platform                                                      |

The [Development Guide](Development-Guide#run-the-tests) lists the commands that test one platform.

## Set up your editor

For the web app and the scripts, install the **ESLint**, **Prettier**, and **Stylelint** extensions or plugins to see problems as you type. For Kotlin, Android Studio shows compiler and Android Lint problems by itself. For Swift, Xcode shows compiler problems, but not those of SwiftLint, so run `pnpm lint:swift` to see them.

## Common problems

| Problem                                   | Fix                                                                                                                         |
| ----------------------------------------- | --------------------------------------------------------------------------------------------------------------------------- |
| "Unable to locate a Java Runtime"         | Install a JDK as in step 1, then open a new terminal                                                                        |
| "SDK location not found"                  | Open the project in Android Studio once, or set `ANDROID_HOME`                                                              |
| The web app cannot find `sharedLogic`     | Run `pnpm build:shared`, because Gradle generates that package                                                              |
| `pnpm: command not found`                 | Open a new terminal, because the installer changes your `PATH`                                                              |
| `node --version` prints the wrong version | Run `fnm use` in the project folder                                                                                         |
| A commit is rejected                      | Run `pnpm lint:fix`, `pnpm check:types`, and `pnpm test:scripts`, fix what they report, stage the changes, and commit again |
