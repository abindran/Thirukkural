import { ColorRole, getColor } from 'sharedLogic';

/** The styles that the CSS variables are set on. */
export interface ColorTarget {
  setProperty: (name: string, value: string) => void;
}

/** A media query that matches while the device is in the dark mode. */
export interface DarkModeQuery {
  addEventListener: (type: 'change', listener: () => void) => void;
  readonly matches: boolean;
}

/** Sets a CSS variable such as `--color-primary` for every shared color, now and each time the device changes between light and dark. Older browsers need this, because they lack `light-dark()`. */
export const applyColors = (target: ColorTarget, darkMode: DarkModeQuery): void => {
  const setColors = (): void => {
    for (const role of ColorRole.values()) {
      target.setProperty(`--color-${role.tokenName}`, getColor(role, darkMode.matches));
    }
  };

  setColors();
  darkMode.addEventListener('change', setColors);
};
