import { defineConfig, devices } from '@playwright/test';

const isCI = process.env['CI'] !== undefined;
const url = 'http://127.0.0.1:4323';

/** Playwright configuration, which tests the built web app. */
export default defineConfig({
  testDir: 'tests/browser',
  testMatch: '*.test.ts',
  outputDir: 'node_modules/.playwright-results',
  timeout: 10_000,
  fullyParallel: true,
  forbidOnly: isCI,
  reporter: 'list',
  use: { baseURL: url, trace: 'retain-on-failure' },
  projects: [
    { name: 'desktop', use: devices['Desktop Chrome'] },
    { name: 'phone', use: devices['Pixel 7'] },
  ],
  webServer: { command: 'vite build && vite preview --host 127.0.0.1 --port 4323 --strictPort', url },
});
