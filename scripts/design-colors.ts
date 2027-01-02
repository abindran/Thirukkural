type Colors = Readonly<Record<string, string>>;

const isRecord = (value: unknown): value is Record<string, unknown> => typeof value === 'object' && value !== null && !Array.isArray(value);

/** Reads the colors in an Android `colors.xml` file, by name. */
export const readAndroidColors = (xml: string): Colors => Object.fromEntries([...xml.matchAll(/<color name="(\w+)">([^<]*)<\/color>/g)].map((match) => [match[1] ?? '', match[2] ?? '']));

/** Lists every color of `mode` that differs between a file and the code, or that only one of them has. */
export const compareColors = (mode: string, documented: unknown, actual: Colors): string[] => {
  const tokens = isRecord(documented) ? documented : {};
  const names = new Set([...Object.keys(actual), ...Object.keys(tokens)]);

  return [...names].filter((name) => tokens[name] !== actual[name]).map((name) => `the ${mode} color "${name}" is ${String(tokens[name])}, but the code has ${String(actual[name])}`);
};
