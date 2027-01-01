import { installSwiftLint, succeeds } from './swiftlint.ts';

const source = 'iosApp/iosApp';

if (process.platform === 'darwin') {
  const swiftLint = await installSwiftLint();

  if (process.argv.includes('--fix')) {
    succeeds('swift', ['format', 'format', '--in-place', '--recursive', '--parallel', source]);
    succeeds(swiftLint, ['lint', '--fix', '--quiet', source]);
  }

  const isFormatted = succeeds('swift', ['format', 'lint', '--strict', '--recursive', '--parallel', source]);
  const isLinted = succeeds(swiftLint, ['lint', '--strict', '--quiet', source]);

  if (isFormatted && isLinted) {
    process.stdout.write('The Swift code has no problems.\n');
  } else {
    process.exitCode = 1;
  }
} else {
  process.stdout.write('Skipped the Swift checks, which need macOS.\n');
}
