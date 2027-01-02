import { test as base } from '@playwright/test';
import { HomePage } from './pages/home-page.ts';

interface Pages {
  homePage: HomePage;
}

/** The Playwright `test` function, which also gives each test the page objects it asks for. */
export const test = base.extend<Pages>({
  homePage: async ({ page }, use) => {
    await use(new HomePage(page));
  },
});

export { expect } from '@playwright/test';
