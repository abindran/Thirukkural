import assert from 'node:assert/strict';
import { spawnSync } from 'node:child_process';
import { test } from 'node:test';
import type { ESLint } from 'eslint';

const isResults = (value: unknown): value is ESLint.LintResult[] => Array.isArray(value);

const lint = (lines: string[], file: string, rule: string): string[] => {
  const { stdout } = spawnSync('node_modules/.bin/eslint', ['--stdin', '--stdin-filename', file, '--format', 'json'], { encoding: 'utf8', input: lines.join('\n') });
  const results: unknown = JSON.parse(stdout);

  assert.ok(isResults(results));

  return results.flatMap(({ messages }) => messages.filter(({ ruleId }) => ruleId?.startsWith(rule) === true).map(({ line, ruleId }) => `${lines[line - 1] ?? ''} ${ruleId ?? ''}`));
};

const unitTest = 'webApp/tests/unit/shared-tokens.test.ts';
const browserTest = 'webApp/tests/browser/colors.test.ts';

test('accepts titles of web tests that start with a verb', () => {
  assert.deepEqual(lint(["test('loads valid content', () => {});", "test('KURAL-1: loads valid content', () => {});", "test.each([])('$name', () => {});"], unitTest, 'vitest/'), []);
});

test('reports titles of web tests that break the standard', () => {
  const lines = ["test('should load', () => {});", "test('Loads content', () => {});", "test('loads content correctly', () => {});", "test('kural-1: loads content', () => {});", "test('KURAL-1 loads content', () => {});"];

  assert.deepEqual(
    lint(lines, unitTest, 'vitest/'),
    lines.map((line) => `${line} vitest/valid-title`),
  );
});

test('reports browser tests that break the standard', () => {
  const lines = ["import { expect, test } from './fixtures.ts';", '', "test('should open', async ({ page }) => {", '  await page.waitForTimeout(100);', "  await expect(page.locator('body')).toBeVisible();", '});'];

  assert.deepEqual(lint(lines, browserTest, 'playwright/'), [`${lines[2] ?? ''} playwright/valid-title`, `${lines[3] ?? ''} playwright/no-wait-for-timeout`]);
  assert.deepEqual(lint(lines, browserTest, 'no-restricted-syntax'), [`${lines[4] ?? ''} no-restricted-syntax`]);
});
