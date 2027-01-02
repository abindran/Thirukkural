import { expect, test } from './fixtures.ts';

test('shows the focus of the keyboard with an outline', async ({ homePage, page }) => {
  await homePage.open();
  await page.keyboard.press('Tab');
  await expect(homePage.greetingButton).toBeFocused();
  await expect(homePage.greetingButton).toHaveCSS('outline-style', 'solid');
  await expect(homePage.greetingButton).toHaveCSS('outline-width', '3px');
});

test('animates a button for people who have no preference', async ({ homePage }) => {
  await homePage.open();
  await expect(homePage.greetingButton).toHaveCSS('transition-duration', '0.2s');
});

test.describe('with less motion', () => {
  test.use({ contextOptions: { reducedMotion: 'reduce' } });

  test('shows and hides the greeting at once', async ({ homePage }) => {
    await homePage.open();
    await expect(homePage.greetingButton).toHaveCSS('transition-duration', '0s');
    await homePage.greetingButton.click();
    await expect(homePage.greeting).toBeVisible();
    await homePage.greetingButton.click();
    await expect(homePage.greeting).toBeHidden();
  });
});
