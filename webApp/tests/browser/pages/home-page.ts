import type { Locator, Page } from '@playwright/test';

/** The page that the web app opens with. */
export class HomePage {
  readonly page: Page;
  readonly body: Locator;
  readonly chapter: Locator;
  readonly firstLine: Locator;
  readonly secondLine: Locator;
  readonly greetingButton: Locator;
  readonly greeting: Locator;

  constructor(page: Page) {
    this.page = page;
    this.body = page.locator('body');
    this.chapter = page.getByRole('heading', { name: 'கடவுள் வாழ்த்து' });
    this.firstLine = page.getByText('அகர முதல எழுத்தெல்லாம் ஆதி');
    this.secondLine = page.getByText('பகவன் முதற்றே உலகு');
    this.greetingButton = page.getByRole('button', { name: 'Click me!' });
    this.greeting = page.getByText('React: Hello, Chrome/');
  }

  async open(): Promise<void> {
    await this.page.goto('/');
  }

  async readStyleSheets(): Promise<string> {
    return this.page.evaluate(async () => {
      const files = await Promise.all([...document.styleSheets].map(async ({ href }) => (href === null ? '' : (await fetch(href)).text())));

      return files.join('');
    });
  }
}
