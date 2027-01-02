import react from '@eslint-react/eslint-plugin';
import js from '@eslint/js';
import vitest from '@vitest/eslint-plugin';
import prettier from 'eslint-config-prettier/flat';
import jsxA11y from 'eslint-plugin-jsx-a11y-x';
import playwright from 'eslint-plugin-playwright';
import reactHooks from 'eslint-plugin-react-hooks';
import { defineConfig, globalIgnores } from 'eslint/config';
import tseslint from 'typescript-eslint';
import { i18nPlugin } from './scripts/i18n-check.ts';

const titleRule = ['error', { disallowedWords: ['should', 'correctly', 'properly'], mustMatch: { test: ['^(?:(?:[A-Z]+-[1-9]\\d*: )?[a-z]+s\\b|\\$name$)', 'Start with a verb such as "loads", after the id of a criterion if it proves one.'] } }] as const;

/** ESLint configuration for the whole project. Formatting is left to Prettier. */
export default defineConfig(
  globalIgnores(['**/build/', '**/dist/', '.gradle/', '.kotlin/', 'iosApp/']),
  { linterOptions: { noInlineConfig: true, reportUnusedDisableDirectives: 'error' } },
  js.configs.recommended,
  tseslint.configs.strictTypeChecked,
  tseslint.configs.stylisticTypeChecked,
  {
    languageOptions: { parserOptions: { projectService: true, tsconfigRootDir: import.meta.dirname } },
    rules: {
      'arrow-body-style': 'error',
      'complexity': ['error', 10],
      'curly': ['error', 'all'],
      'default-case-last': 'error',
      'eqeqeq': 'error',
      'max-depth': ['error', 3],
      'no-alert': 'error',
      'no-console': 'error',
      'no-else-return': ['error', { allowElseIf: false }],
      'no-implicit-coercion': 'error',
      'no-nested-ternary': 'error',
      'no-param-reassign': ['error', { props: true }],
      'no-restricted-imports': ['error', { patterns: [{ regex: '^(\\.{0,2}/|[@~]/).*\\.css(\\?|$)', message: 'Write project styles in .scss files.' }] }],
      'no-restricted-syntax': ['error', { selector: 'JSXOpeningElement[name.name="style"]', message: 'Write styles in .scss files.' }],
      'no-self-compare': 'error',
      'no-template-curly-in-string': 'error',
      'no-unneeded-ternary': 'error',
      'no-useless-rename': 'error',
      'object-shorthand': 'error',
      'prefer-template': 'error',
      '@typescript-eslint/ban-ts-comment': ['error', { 'ts-check': false, 'ts-expect-error': true, 'ts-ignore': true, 'ts-nocheck': true }],
      '@typescript-eslint/consistent-type-exports': 'error',
      '@typescript-eslint/consistent-type-imports': 'error',
      '@typescript-eslint/explicit-function-return-type': ['error', { allowExpressions: true }],
      '@typescript-eslint/explicit-module-boundary-types': 'error',
      '@typescript-eslint/no-import-type-side-effects': 'error',
      '@typescript-eslint/no-floating-promises': ['error', { allowForKnownSafeCalls: [{ from: 'package', package: 'node:test', name: 'test' }] }],
      '@typescript-eslint/no-shadow': 'error',
      '@typescript-eslint/no-unsafe-type-assertion': 'error',
      '@typescript-eslint/promise-function-async': 'error',
      '@typescript-eslint/require-array-sort-compare': 'error',
      '@typescript-eslint/strict-boolean-expressions': 'error',
      '@typescript-eslint/switch-exhaustiveness-check': 'error',
    },
  },
  { files: ['webApp/src/**/*.{ts,tsx}'], extends: [react.configs['strict-type-checked'], reactHooks.configs.flat['recommended-latest'], jsxA11y.configs.strict, react.configs['disable-conflict-eslint-plugin-react-hooks']] },
  { files: ['webApp/src/**/*.{ts,tsx}'], plugins: { i18n: i18nPlugin }, rules: { 'i18n/i18n-check': 'error' } },
  {
    files: ['webApp/tests/unit/**/*.test.ts'],
    plugins: { vitest },
    rules: {
      'vitest/consistent-test-it': ['error', { fn: 'test', withinDescribe: 'test' }],
      'vitest/max-nested-describe': ['error', { max: 2 }],
      'vitest/no-focused-tests': 'error',
      'vitest/no-identical-title': 'error',
      'vitest/valid-title': [...titleRule],
    },
  },
  {
    files: ['webApp/tests/browser/**/*.ts'],
    extends: [playwright.configs['flat/recommended']],
    rules: {
      'playwright/expect-expect': ['error', { assertFunctionPatterns: ['^expect'] }],
      'playwright/max-nested-describe': ['error', { max: 2 }],
      'playwright/no-raw-locators': ['error', { allowed: ['html', 'body'] }],
      'playwright/valid-title': [...titleRule],
    },
  },
  {
    files: ['webApp/tests/browser/*.test.ts'],
    rules: { 'no-restricted-syntax': ['error', { selector: 'CallExpression[callee.property.name=/^(getBy|locator$)/]', message: 'Find elements in a page object in webApp/tests/browser/pages/.' }] },
  },
  prettier,
);
