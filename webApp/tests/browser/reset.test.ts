import { expect, test } from './fixtures.ts';

test.beforeEach(async ({ homePage }) => {
  await homePage.open();
});

test('removes the margins that browsers add', async ({ homePage }) => {
  await expect(homePage.body).toHaveCSS('margin', '0px');
  await expect(homePage.chapter).toHaveCSS('margin', '0px');
});

test('fits the page on the screen without scrolling', async ({ homePage, page }) => {
  await expect(homePage.greetingButton).toBeVisible();
  expect(await page.evaluate(() => document.documentElement.scrollHeight - window.innerHeight)).toBe(0);
});

test('keeps Safari on a phone from enlarging text by itself', async ({ homePage }) => {
  expect(await homePage.readStyleSheets()).toContain('-webkit-text-size-adjust:100%');
});
