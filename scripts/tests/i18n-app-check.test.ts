import assert from 'node:assert/strict';
import { test } from 'node:test';
import { checkI18nApp, type AppLanguage } from '../i18n-app-check.ts';

const reported: Record<AppLanguage, string[]> = {
  kotlin: ['Text("Click me!")', 'Text("hello")', 'Text("""hello""")', 'Text("$count items")', `Text("\${count} items")`, `Text("\${list.map { it }} items")`, 'val quote = \'"\'; val name = "Hello"', 'Text("வணக்கம்")', 'Text("\\"hi\\"")', 'Text("\\u0041")', 'getProperty("java.version")', 'error("Something failed")', '@Preview(name = "Dark mode")', 'Text("#added")', 'Text("#fbf7f0 page")'],
  swift: ['Text("hello")', 'Text("\\(count) items")', 'Text("\\(add(1, 2)) items")', 'let message = """\n  Hello there\n  """', 'Image(systemName: "star")', 'fatalError("Something failed")'],
};

const accepted: Record<AppLanguage, string[]> = {
  kotlin: ['val page = "#fbf7f0"', 'Text(dictionary.greetingButton)', 'Text("42")', 'Text("")', 'Text("\\n")', `Text("$name: \${other.text}")`, "val letter = 'a'", '// Text("Hello there")', '/* Text("Hello") /* nested */ Text("Hello") */', 'val brand = "Android" // No I18N', 'val brand = "Android" /* No I18N */', '// No I18N\nval brand = "Android"', `val version = "Java \${getProperty("java.version")}" // No I18N`],
  swift: ['Text(dictionary.greetingButton)', 'Text("\\(name): \\(value)")', 'let brand = "Android" // No I18N', '/// Shows "Hello there".'],
};

for (const language of ['kotlin', 'swift'] as const) {
  for (const code of reported[language]) {
    test(`reports ${language} ${JSON.stringify(code)}`, () => {
      assert.deepEqual(
        checkI18nApp(code, language).map(({ message }) => message.slice(0, 6)),
        ['Move "'],
      );
    });
  }

  for (const code of accepted[language]) {
    test(`accepts ${language} ${JSON.stringify(code)}`, () => {
      assert.deepEqual(checkI18nApp(code, language), []);
    });
  }
}

test('names the line and the text', () => {
  assert.deepEqual(checkI18nApp('val a = 1\n\nText("Hello")', 'kotlin'), [{ line: 3, message: 'Move "Hello" to the dictionaries in sharedLogic, or mark it with a "No I18N" comment if users never see it or it must not be translated.' }]);
});

test('checks the strings inside an interpolation and after it', () => {
  assert.deepEqual(
    checkI18nApp('Text("\\(name("id"))")\nText("one")', 'swift').map(({ line }) => line),
    [1, 2],
  );
});

test('reports a No I18N comment that excludes nothing', () => {
  assert.deepEqual(checkI18nApp('// No I18N\nval id = 1', 'kotlin'), [{ line: 1, message: 'Remove this "No I18N" comment. It excludes nothing.' }]);
});
