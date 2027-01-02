import { expect, test } from './fixtures.ts';

test.beforeEach(async ({ homePage }) => {
  await homePage.open();
});

test('enlarges the couplet in a wide window', async ({ homePage, page }) => {
  await page.setViewportSize({ width: 839, height: 640 });
  await expect(homePage.firstLine).toHaveCSS('font-size', '20px');
  await page.setViewportSize({ width: 840, height: 640 });
  await expect(homePage.firstLine).toHaveCSS('font-size', '28px');
});

test('keeps the couplet off the edges of a narrow phone', async ({ homePage, page }) => {
  await page.setViewportSize({ width: 240, height: 640 });
  await expect
    .poll(async () => {
      const box = await homePage.firstLine.boundingBox();

      return box !== null && box.x >= 24 && box.x + box.width <= 216.5;
    })
    .toBe(true);
});

test('makes the button large enough to touch', async ({ homePage }) => {
  const box = await homePage.greetingButton.boundingBox();

  expect(box?.height).toBeGreaterThanOrEqual(48);
});
