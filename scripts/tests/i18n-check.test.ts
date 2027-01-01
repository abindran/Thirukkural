import assert from 'node:assert/strict';
import { test } from 'node:test';
import { Linter } from 'eslint';
import tseslint from 'typescript-eslint';
import { i18nPlugin } from '../i18n-check.ts';

const linter = new Linter();
const ruleId = 'i18n/i18n-check';

const check = (code: string): string[] =>
  linter
    .verify(code, [{ files: ['**/*.tsx'], languageOptions: { parser: tseslint.parser, parserOptions: { ecmaFeatures: { jsx: true } } }, plugins: { i18n: i18nPlugin }, rules: { [ruleId]: 'error' } }], { filename: 'file.tsx' })
    .filter((problem) => problem.fatal === true || problem.ruleId === ruleId)
    .map((problem) => problem.messageId ?? problem.message);

const hardcoded = ['<h1>Hello</h1>;', '<p>{"hello"}</p>;', '<img alt="Portrait" />;', '<Card heading="Read more" />;', '<Menu.Item heading="Read more" />;', '<p>{ready ? "Ready" : `Not ready`}</p>;', '<p>{ready && "Ready"}</p>;', '<p>\n  Hello\n</p>;', "const label = 'Hello there';", "const label = 'Hello';", `const label = \`Hello \${name}\`;`, "const label = 'Hello ' + name;"];

const allowed = ['<h1>{dictionary.appName}</h1>;', '<p>42</p>;', '<p className="My class">{text}</p>;', '<p className={open ? "Box open" : "Box"}>{text}</p>;', '<Card className="My class" />;', '<a href="/about">{text}</a>;', '<p>\n  {/* No I18N */}\n  {"React"}\n</p>;', "import x from 'Some module';", "const id = 'root';", "throw new Error('Something failed');", "const same = name === 'Hello there';", "const map = { 'Hello there': 1 };", "type Name = 'Hello there';", "const brand = 'Ant Design'; // No I18N", "// No I18N\nconst brand = 'Ant Design';"];

for (const code of hardcoded) {
  test(`reports ${JSON.stringify(code)}`, () => {
    assert.deepEqual([...new Set(check(code))], ['untranslated']);
  });
}

for (const code of allowed) {
  test(`accepts ${JSON.stringify(code)}`, () => {
    assert.deepEqual(check(code), []);
  });
}

test('reports a No I18N comment that excludes nothing', () => {
  assert.deepEqual(check("// No I18N\nconst id = 'root';"), ['unusedExclusion']);
});
