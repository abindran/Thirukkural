import { expect, test } from './fixtures.ts';

test.beforeEach(async ({ homePage }) => {
  await homePage.open();
});

test('hides the greeting at first', async ({ homePage }) => {
  await expect(homePage.greetingButton).toBeVisible();
  await expect(homePage.greeting).toBeHidden();
});

test('shows the greeting from the shared Kotlin code after a click', async ({ homePage }) => {
  await homePage.greetingButton.click();
  await expect(homePage.greeting).toBeVisible();
});

test('removes the greeting after a second click', async ({ homePage }) => {
  await homePage.greetingButton.click();
  await expect(homePage.greeting).toBeVisible();
  await homePage.greetingButton.click();
  await expect(homePage.greeting).not.toBeAttached();
});
