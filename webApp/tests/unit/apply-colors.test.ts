import { expect, test } from 'vitest';
import { applyColors } from '../../src/styles/applyColors.ts';

const start = (isDark: boolean): { change: (isDark: boolean) => void; variables: Map<string, string> } => {
  const variables = new Map<string, string>();
  const listeners: (() => void)[] = [];
  const darkMode = { addEventListener: (_type: 'change', listener: () => void) => listeners.push(listener), matches: isDark };

  applyColors({ setProperty: (name, value) => variables.set(name, value) }, darkMode);

  return {
    change: (isNowDark) => {
      darkMode.matches = isNowDark;

      for (const listener of listeners) {
        listener();
      }
    },
    variables,
  };
};

test('sets every color as a plain value that older browsers can read', () => {
  const { variables } = start(false);

  expect(variables.size).toBe(24);

  for (const [name, value] of variables) {
    expect(name).toMatch(/^--color-[a-z-]+$/);
    expect(value).toMatch(/^#[\da-f]{6}$/);
  }
});

test('uses the colors of the mode that the device is in', () => {
  expect(start(false).variables.get('--color-primary')).toBe('#874d00');
  expect(start(true).variables.get('--color-primary')).toBe('#d89614');
});

test('follows the device when its mode changes', () => {
  const { change, variables } = start(false);

  change(true);
  expect(variables.get('--color-background')).toBe('#14100c');
  change(false);
  expect(variables.get('--color-background')).toBe('#fbf7f0');
});
