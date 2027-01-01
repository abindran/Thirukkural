import { globSync, readFileSync } from 'node:fs';
import { checkI18nApp, type AppLanguage } from './i18n-app-check.ts';

const dictionaryFolder = '/commonMain/kotlin/org/uyil/thirukkural/i18n/';
const sources: { language: AppLanguage; pattern: string }[] = [
  { language: 'kotlin', pattern: '*/src/**/*.kt' },
  { language: 'swift', pattern: 'iosApp/iosApp/**/*.swift' },
];

const isChecked = (file: string): boolean => !file.includes(dictionaryFolder) && !/\/src\/(?:test|\w*Test)\//.test(file);

const problems = sources.flatMap(({ language, pattern }) => {
  const files = globSync(pattern).filter(isChecked).sort();

  return files.length === 0 ? [`${pattern} matches no files. Update scripts/check-i18n-app.ts.`] : files.flatMap((file) => checkI18nApp(readFileSync(file, 'utf8'), language).map(({ line, message }) => `${file}:${line.toString()} ${message}`));
});

if (problems.length > 0) {
  process.stderr.write(`The apps have hardcoded text:\n${problems.map((problem) => `  ${problem}`).join('\n')}\n`);
  process.exitCode = 1;
} else {
  process.stdout.write('The Kotlin and Swift code has no hardcoded text.\n');
}
