import assert from 'node:assert/strict';
import { readFileSync } from 'node:fs';
import { test } from 'node:test';
import { findOverriddenSettings } from '../xcode-settings.ts';

const config = 'PRODUCT_NAME=Thirukkural\n\nSWIFT_VERSION=6.0\nSWIFT_STRICT_MEMORY_SAFETY = YES\n';

test('finds a setting that the Xcode project overrides', () => {
  assert.deepEqual(findOverriddenSettings(config, '\t\t\t\tSWIFT_VERSION = 5.0;\n'), ['SWIFT_VERSION']);
});

test('finds an override for one platform', () => {
  assert.deepEqual(findOverriddenSettings(config, '\t\t\t\t"SWIFT_VERSION[sdk=iphoneos*]" = 5.0;\n'), ['SWIFT_VERSION']);
});

test('accepts other settings in the Xcode project', () => {
  assert.deepEqual(findOverriddenSettings(config, '\t\t\t\tSWIFT_OPTIMIZATION_LEVEL = "-Onone";\n\t\t\t\tPRODUCT_NAME = Other;\n'), []);
});

test('the Xcode project of the iOS app overrides no Swift setting', () => {
  assert.deepEqual(findOverriddenSettings(readFileSync('iosApp/Configuration/Config.xcconfig', 'utf8'), readFileSync('iosApp/iosApp.xcodeproj/project.pbxproj', 'utf8')), []);
});
