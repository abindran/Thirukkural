import assert from 'node:assert/strict';
import { test } from 'node:test';
import { compareTokens, readAndroidColors, readTextStyles } from '../design-tokens.ts';

const actual = { background: '#fbf7f0', primary: '#874d00' };

test('accepts the colors that the code has', () => {
  assert.deepEqual(compareTokens('light color', { ...actual }, actual), []);
});

test('reports a different color', () => {
  assert.deepEqual(compareTokens('light color', { ...actual, primary: '#2f54eb' }, actual), ['the light color "primary" is #2f54eb, but the code has #874d00']);
});

test('reports a color that only one of them has', () => {
  assert.deepEqual(compareTokens('dark color', { background: '#fbf7f0', accent: '#000000' }, actual), ['the dark color "primary" is undefined, but the code has #874d00', 'the dark color "accent" is #000000, but the code has undefined']);
});

test('reports every color when the design file has none', () => {
  assert.equal(compareTokens('light color', undefined, actual).length, 2);
});

test('reads the colors of an Android file', () => {
  assert.deepEqual(readAndroidColors('<resources>\n  <color name="background">#fbf7f0</color>\n  <color name="page">#14100c</color>\n</resources>'), { background: '#fbf7f0', page: '#14100c' });
  assert.deepEqual(readAndroidColors('<resources></resources>'), {});
});

test('reads the text styles of the design file', () => {
  assert.deepEqual(readTextStyles({ title: { fontFamily: 'Tiro Tamil', fontSize: '24px', lineHeight: 1.5 }, body: { fontSize: '16px' } }), { 'title fontFamily': 'Tiro Tamil', 'title fontSize': '24px', 'title lineHeight': '1.5', 'body fontSize': '16px' });
  assert.deepEqual(readTextStyles(undefined), {});
});
