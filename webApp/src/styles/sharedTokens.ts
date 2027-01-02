import type { Importer } from 'sass';
import { ColorRole, getColor, TextRole } from 'sharedLogic';

const moduleUrl = 'shared:tokens';

const sassMap = (entries: readonly (readonly [string, string])[]): string => `(${entries.map(([name, value]) => `'${name}': ${value}`).join(', ')})`;

const readColors = (isDark: boolean): string => sassMap(ColorRole.values().map((role) => [role.tokenName, getColor(role, isDark)]));

const readTextStyles = (): string => sassMap(TextRole.values().map(({ fontFamily, fontSize, lineHeight, tokenName }) => [tokenName, `(${fontSize.toString()}, ${lineHeight.toString()}, ${typeof fontFamily === 'string' ? `"'${fontFamily}'"` : 'null'})`]));

/** Gives SCSS the colors and text styles of `sharedLogic` as the maps `$light`, `$dark`, and `$typography` with `@use 'shared:tokens'`. */
export const sharedTokenImporter: Importer<'sync'> = {
  canonicalize: (url) => (url === moduleUrl ? new URL(url) : null),
  load: () => ({ contents: `$light: ${readColors(false)};\n$dark: ${readColors(true)};\n$typography: ${readTextStyles()};\n`, syntax: 'scss' }),
};
