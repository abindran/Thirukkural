import { lint } from '@google/design.md/linter';

type Tokens = Readonly<Record<string, string>>;

const isRecord = (value: unknown): value is Record<string, unknown> => typeof value === 'object' && value !== null && !Array.isArray(value);

/** Reads the colors in an Android `colors.xml` file, by name. */
export const readAndroidColors = (xml: string): Tokens => Object.fromEntries([...xml.matchAll(/<color name="(\w+)">([^<]*)<\/color>/g)].map((match) => [match[1] ?? '', match[2] ?? '']));

/** Lists the properties of tokens that have several, such as text styles and motion, by token and property, such as `title fontSize`. */
export const readTokenGroups = (groups: unknown): Tokens => Object.fromEntries(Object.entries(isRecord(groups) ? groups : {}).flatMap(([name, properties]) => Object.entries(isRecord(properties) ? properties : {}).map(([property, value]) => [`${name} ${property}`, String(value)])));

/** Lists every token of `kind`, such as `light color`, that differs between a file and the code, or that only one of them has. */
export const compareTokens = (kind: string, documented: unknown, actual: Tokens): string[] => {
  const tokens = isRecord(documented) ? documented : {};
  const names = new Set([...Object.keys(actual), ...Object.keys(tokens)]);

  return [...names].filter((name) => tokens[name] !== actual[name]).map((name) => `the ${kind} "${name}" is ${String(tokens[name])}, but the code has ${String(actual[name])}`);
};

/** Lists the errors and warnings of Google's checker for the DESIGN.md format in the text of a design file. */
export const checkDesignFormat = (text: string): string[] =>
  lint(text)
    .findings.filter(({ severity }) => severity !== 'info')
    .map(({ message, path }) => (path === undefined ? message : `${path}: ${message}`));
