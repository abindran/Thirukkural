import { expect, test } from './fixtures.ts';

test.beforeEach(async ({ homePage }) => {
  await homePage.open();
});

test('shows the first couplet below the name of its chapter', async ({ homePage }) => {
  await expect(homePage.chapter).toBeVisible();
  await expect(homePage.firstLine).toBeVisible();
  await expect(homePage.secondLine).toBeVisible();
});

test('shows the couplet in the font that it downloads', async ({ homePage, page }) => {
  await expect(homePage.firstLine).toHaveCSS('font-family', /^"Tiro Tamil"/);
  await expect(homePage.firstLine).toHaveCSS('font-size', '20px');
  await expect.poll(async () => page.evaluate(() => [...document.fonts].filter(({ status }) => status === 'loaded').map(({ family }) => family.replaceAll('"', '')))).toContain('Tiro Tamil');
});

test('downloads the Tamil font once', async ({ homePage, page }) => {
  const downloads: string[] = [];

  page.on('request', (request) => {
    if (request.url().includes('tiro-tamil-tamil')) {
      downloads.push(request.url());
    }
  });

  await page.reload({ waitUntil: 'networkidle' });
  await expect(homePage.firstLine).toBeVisible();
  expect(downloads).toHaveLength(1);
});

test('breaks a word that is wider than the phone', async ({ homePage, page }) => {
  await page.setViewportSize({ width: 320, height: 640 });
  await homePage.secondLine.evaluate((line) => {
    line.replaceChildren('எழுத்தெல்லாம்'.repeat(6));
  });
  expect(await page.evaluate(() => document.documentElement.scrollWidth)).toBeLessThanOrEqual(320);
});

test('keeps the couplet inside a narrow phone', async ({ homePage, page }) => {
  await page.setViewportSize({ width: 320, height: 640 });
  await expect(homePage.firstLine).toBeVisible();
  expect(await page.evaluate(() => document.documentElement.scrollWidth)).toBeLessThanOrEqual(320);
});
