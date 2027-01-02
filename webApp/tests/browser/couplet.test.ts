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

test('breaks a title that is wider than the phone', async ({ homePage, page }) => {
  await page.setViewportSize({ width: 320, height: 640 });
  await homePage.chapter.evaluate((title) => {
    title.replaceChildren('எழுத்தெல்லாம்'.repeat(6));
  });
  await expect.poll(async () => page.evaluate(() => document.documentElement.scrollWidth)).toBeLessThanOrEqual(320);
});

for (const { rootSize, width } of [
  { rootSize: '100%', width: 240 },
  { rootSize: '100%', width: 320 },
  { rootSize: '200%', width: 320 },
  { rootSize: '100%', width: 840 },
  { rootSize: '200%', width: 840 },
]) {
  test(`keeps each line of the couplet whole at ${width.toString()}px with text at ${rootSize}`, async ({ homePage, page }) => {
    await page.setViewportSize({ width, height: 640 });
    await page.evaluate((size) => {
      document.documentElement.style.setProperty('font-size', size);
    }, rootSize);

    for (const line of [homePage.firstLine, homePage.secondLine]) {
      await expect.poll(async () => line.evaluate((element) => element.getBoundingClientRect().right <= document.documentElement.clientWidth)).toBe(true);
      expect(await line.evaluate((element) => element.getBoundingClientRect().height / parseFloat(getComputedStyle(element).fontSize))).toBeCloseTo(1.6, 1);
    }
  });
}

test('shrinks both lines of the couplet by the same amount', async ({ homePage, page }) => {
  const readSize = async (line: typeof homePage.firstLine): Promise<number> => line.evaluate((element) => parseFloat(getComputedStyle(element).fontSize));

  await page.setViewportSize({ width: 240, height: 640 });
  await expect.poll(async () => readSize(homePage.firstLine)).toBeLessThan(20);
  expect(await readSize(homePage.secondLine)).toBe(await readSize(homePage.firstLine));
});
