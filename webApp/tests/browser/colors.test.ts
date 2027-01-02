import { expect, test } from './fixtures.ts';
import type { HomePage } from './pages/home-page.ts';

const light = { background: 'rgb(251, 247, 240)', button: 'rgb(135, 77, 0)', label: 'rgb(255, 255, 255)', text: 'rgb(36, 28, 21)' };
const dark = { background: 'rgb(20, 16, 12)', button: 'rgb(216, 150, 20)', label: 'rgb(0, 0, 0)', text: 'rgb(237, 227, 214)' };

const expectColors = async ({ body, greetingButton }: HomePage, colors: typeof light): Promise<void> => {
  await expect(body).toHaveCSS('background-color', colors.background);
  await expect(body).toHaveCSS('color', colors.text);
  await expect(greetingButton).toHaveCSS('background-color', colors.button);
  await expect(greetingButton).toHaveCSS('color', colors.label);
};

test.use({ colorScheme: 'light' });

test('uses the light colors on a light device', async ({ homePage }) => {
  await homePage.open();
  await expectColors(homePage, light);
});

test('follows the device when its mode changes', async ({ homePage, page }) => {
  await homePage.open();
  await page.emulateMedia({ colorScheme: 'dark' });
  await expectColors(homePage, dark);
  await page.emulateMedia({ colorScheme: 'light' });
  await expectColors(homePage, light);
});

test.describe('on a dark device', () => {
  test.use({ colorScheme: 'dark' });

  test('uses the dark colors', async ({ homePage }) => {
    await homePage.open();
    await expectColors(homePage, dark);
  });
});
