import assert from 'node:assert/strict';
import { readFileSync } from 'node:fs';
import { test } from 'node:test';

const readSwiftSettings = (file: string): string[] => [...readFileSync(file, 'utf8').matchAll(/^\s*"?(SWIFT_\w+)[^=\n]*=/gm)].map((match) => match[1] ?? '');

const sharedSettings = readSwiftSettings('iosApp/Configuration/Config.xcconfig');
const projectSettings = readSwiftSettings('iosApp/iosApp.xcodeproj/project.pbxproj');

test('finds Swift settings in both files', () => {
  assert.ok(sharedSettings.includes('SWIFT_VERSION'));
  assert.notEqual(projectSettings.length, 0);
});

test('the Xcode project does not override the Swift settings in Config.xcconfig', () => {
  const overrides = projectSettings.filter((name) => sharedSettings.includes(name));

  assert.deepEqual(overrides, []);
});
