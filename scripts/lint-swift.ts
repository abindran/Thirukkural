import { readFileSync } from 'node:fs';
import { installSwiftLint, succeeds } from './swiftlint.ts';
import { findOverriddenSettings } from './xcode-settings.ts';

const source = 'iosApp/iosApp';
const configFile = 'iosApp/Configuration/Config.xcconfig';
const projectFile = 'iosApp/iosApp.xcodeproj/project.pbxproj';
const overridden = findOverriddenSettings(readFileSync(configFile, 'utf8'), readFileSync(projectFile, 'utf8'));

if (overridden.length > 0) {
  process.stderr.write(`${projectFile} overrides these settings of ${configFile}: ${overridden.join(', ')}. Remove them from the project file.\n`);
  process.exitCode = 1;
}

if (process.platform === 'darwin') {
  const swiftLint = await installSwiftLint();

  if (process.argv.includes('--fix')) {
    succeeds('swift', ['format', 'format', '--in-place', '--recursive', '--parallel', source]);
    succeeds(swiftLint, ['lint', '--fix', '--quiet', source]);
  }

  const isFormatted = succeeds('swift', ['format', 'lint', '--strict', '--recursive', '--parallel', source]);
  const isLinted = succeeds(swiftLint, ['lint', '--strict', '--quiet', source]);

  if (isFormatted && isLinted && overridden.length === 0) {
    process.stdout.write('The Swift code has no problems.\n');
  } else {
    process.exitCode = 1;
  }
} else {
  process.stdout.write('Skipped the Swift checks, which need macOS.\n');
}
