import assert from 'node:assert/strict';
import { test } from 'node:test';
import { compareColors, readAndroidColors } from '../design-colors.ts';

const actual = { background: '#fbf7f0', primary: '#874d00' };

test('accepts the colors that the code has', () => {
  assert.deepEqual(compareColors('light', { ...actual }, actual), []);
});

test('reports a different color', () => {
  assert.deepEqual(compareColors('light', { ...actual, primary: '#2f54eb' }, actual), ['the light color "primary" is #2f54eb, but the code has #874d00']);
});

test('reports a color that only one of them has', () => {
  assert.deepEqual(compareColors('dark', { background: '#fbf7f0', accent: '#000000' }, actual), ['the dark color "primary" is undefined, but the code has #874d00', 'the dark color "accent" is #000000, but the code has undefined']);
});

test('reports every color when the design file has none', () => {
  assert.equal(compareColors('light', undefined, actual).length, 2);
});

test('reads the colors of an Android file', () => {
  assert.deepEqual(readAndroidColors('<resources>\n  <color name="background">#fbf7f0</color>\n  <color name="page">#14100c</color>\n</resources>'), { background: '#fbf7f0', page: '#14100c' });
  assert.deepEqual(readAndroidColors('<resources></resources>'), {});
});
