import { defineConfig } from 'vitest/config';

/** Vitest configuration, which tests plain functions. Playwright tests the components in a browser. */
export default defineConfig({
  test: {
    include: ['tests/unit/**/*.test.ts'],
    coverage: {
      include: ['src/**/*.ts'],
      reporter: ['text'],
      reportsDirectory: 'node_modules/.vitest-coverage',
      thresholds: { branches: 80, functions: 90, lines: 90, statements: 90 },
    },
  },
});
