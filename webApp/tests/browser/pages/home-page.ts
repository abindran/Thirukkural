import type { Locator, Page } from '@playwright/test';

/** The page that the web app opens with. */
export class HomePage {
  readonly page: Page;
  readonly body: Locator;
  readonly greetingButton: Locator;
  readonly greeting: Locator;

  constructor(page: Page) {
    this.page = page;
    this.body = page.locator('body');
    this.greetingButton = page.getByRole('button', { name: 'Click me!' });
    this.greeting = page.getByText('React: Hello, Chrome/');
  }

  async open(): Promise<void> {
    await this.page.goto('/');
  }
}
