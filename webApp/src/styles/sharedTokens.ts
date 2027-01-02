import type { Importer } from 'sass';
import { ColorRole, Corner, getColor, Space, TextRole } from 'sharedLogic';

const moduleUrl = 'shared:tokens';

const sassMap = (entries: readonly (readonly [string, string])[]): string => `(${entries.map(([name, value]) => `'${name}': ${value}`).join(', ')})`;

const readColors = (isDark: boolean): string => sassMap(ColorRole.values().map((role) => [role.tokenName, getColor(role, isDark)]));

const readTextStyles = (): string => sassMap(TextRole.values().map(({ fontFamily, fontSize, lineHeight, tokenName }) => [tokenName, `(${fontSize.toString()}, ${lineHeight.toString()}, ${typeof fontFamily === 'string' ? `"'${fontFamily}'"` : 'null'})`]));

const readSpaces = (): string => sassMap(Space.values().map(({ size, tokenName }) => [tokenName, size.toString()]));

const readCorners = (): string => sassMap(Corner.values().map(({ radius, tokenName }) => [tokenName, radius.toString()]));

/** Gives SCSS the design values of `sharedLogic` as the maps `$light`, `$dark`, `$typography`, `$spacing`, and `$rounded` with `@use 'shared:tokens'`. */
export const sharedTokenImporter: Importer<'sync'> = {
  canonicalize: (url) => (url === moduleUrl ? new URL(url) : null),
  load: () => ({ contents: `$light: ${readColors(false)};\n$dark: ${readColors(true)};\n$typography: ${readTextStyles()};\n$spacing: ${readSpaces()};\n$rounded: ${readCorners()};\n`, syntax: 'scss' }),
};
