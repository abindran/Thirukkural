# Tests of the web app

The tests are in `webApp/tests/`, named `<subject>.test.ts` and grouped by type:

- `webApp/tests/unit/` calls plain functions directly, and compiles SCSS that has logic, with Vitest. Prefer this type. `webApp/vitest.config.ts` sets the lowest coverage allowed for the `.ts` files in `webApp/src/`.
- `webApp/tests/browser/` opens the built app in Chromium with Playwright, at the size of a desktop and of a phone. Use it for components and for what a visitor sees and does. NEVER test a component in a simulated browser such as jsdom.

Logic in `sharedLogic/` has its own Kotlin tests. Here, test only that the app uses it.

## Titles

- Start a title with a verb in the present tense, and say the result and, if it matters, the situation, as in `uses the light colors on a light device`. NEVER use "should", or vague words such as "correctly".
- Start the title of a test that proves an acceptance criterion with its id, as in `KURAL-1: finds a couplet`.
- Test one behavior per title. Use `describe` only to group several tests or to give them the same settings, at most two levels deep.

## Browser tests

- ALWAYS use the Page Object Model: a class in `webApp/tests/browser/pages/` describes each kind of page, and the tests use it instead of finding elements themselves. It holds locators and actions, never assertions. Add a locator only when a test needs it.
- Import `test` and `expect` from `webApp/tests/browser/fixtures.ts`, and ask for a page object by name, as in `async ({ homePage }) => {}`. Add a new page object there.
- Find elements by role and name first, then by text, never by class name. ESLint allows a CSS selector only for `html` and `body`.
- Make every test work alone and in any order.
- Use assertions that wait, such as `await expect(button).toBeVisible()`. NEVER wait for a fixed time.
- Before checking that something is missing, check that the right page is open. Otherwise the test also passes on an empty page.
- NEVER compare screenshots, because they differ between computers.

`pnpm lint` checks the titles and many of these rules. Review the rest yourself.

## Running

- `pnpm test:web` runs both types. `pnpm --filter webApp test:unit` and `pnpm --filter webApp test:browser` run one, and need `pnpm build:shared` first if the Kotlin code changed. Only `pnpm test:web` checks the coverage, so the pre-commit hook does not.
- On a new machine, or after an update of `@playwright/test`, run `pnpm --filter webApp exec playwright install --only-shell chromium` first.
- When a browser test fails, Playwright prints where its trace is. Open it with `pnpm --filter webApp exec playwright show-trace <file>`.
