import { compileString } from 'sass';
import { expect, test } from 'vitest';
import { sharedTokenImporter } from '../../src/styles/sharedTokens.ts';

const { css } = compileString("@use 'tokens';\n@include tokens.variables;", { importers: [sharedTokenImporter], loadPaths: ['src/styles'] });
const [light = '', reducedMotion = '', dark = ''] = css.split(/@media [^{]+/);

const readVariables = (styles: string, kind: string): Map<string, string> => new Map([...styles.matchAll(/--([a-z]+)-([a-z-]+): ([^;]+);/g)].filter((match) => match[1] === kind).map((match) => [match[2] ?? '', match[3] ?? '']));

test.for([
  { mode: 'light', primary: '#874d00', styles: light },
  { mode: 'dark', primary: '#d89614', styles: dark },
])('sets every $mode color as a plain value that older browsers can read', ({ primary, styles }) => {
  const colors = readVariables(styles, 'color');

  expect(colors.size).toBe(24);
  expect(colors.get('primary')).toBe(primary);

  for (const color of colors.values()) {
    expect(color).toMatch(/^#[\da-f]{6}$/);
  }
});

test('sets a variable for every text style', () => {
  expect([...readVariables(light, 'font').keys()]).toEqual(['couplet', 'couplet-large', 'title', 'body', 'caption']);
});

test('sets spaces that grow with the text and corners that do not', () => {
  expect(Object.fromEntries(readVariables(light, 'spacing'))).toMatchObject({ 'content-width': '56rem', 'control': '3rem', 'md': '1rem', 'xs': '0.25rem' });
  expect(Object.fromEntries(readVariables(light, 'rounded'))).toEqual({ lg: '8px', md: '6px', sm: '4px' });
});

test('sets the motion, and turns it off for people who prefer less of it', () => {
  expect(Object.fromEntries(readVariables(light, 'motion'))).toEqual({ 'enter': '300ms cubic-bezier(0.08, 0.82, 0.17, 1)', 'exit': '200ms cubic-bezier(0.78, 0.14, 0.15, 0.86)', 'state-change': '200ms cubic-bezier(0.645, 0.045, 0.355, 1)' });
  expect(Object.fromEntries(readVariables(reducedMotion, 'motion'))).toEqual({ 'enter': '0s', 'exit': '0s', 'state-change': '0s' });
});

test('shows couplets in Tiro Tamil first', () => {
  expect(readVariables(light, 'font').get('couplet')).toMatch(/^1\.25rem \/ 1\.6 'Tiro Tamil', -apple-system, /);
});

test('prefers the Tamil fonts of the system for other text', () => {
  expect(readVariables(light, 'font').get('body')).toMatch(/^1rem \/ 1\.5 -apple-system, .*'Nirmala UI', 'Noto Sans Tamil', 'Tamil Sangam MN', 'Tiro Tamil', sans-serif$/);
});
