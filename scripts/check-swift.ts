import { spawnSync } from 'node:child_process';
import { mkdirSync, writeFileSync } from 'node:fs';
import { installSwiftLint, succeeds } from './swiftlint.ts';

const buildFolder = 'iosApp/build';
const logFile = `${buildFolder}/xcodebuild.log`;

const { error, status, stdout, stderr } = spawnSync('xcodebuild', ['clean', 'build', '-project', 'iosApp/iosApp.xcodeproj', '-scheme', 'iosApp', '-configuration', 'Debug', '-destination', 'generic/platform=iOS Simulator', '-derivedDataPath', buildFolder, 'ARCHS=arm64', 'CODE_SIGNING_ALLOWED=NO'], { encoding: 'utf8', maxBuffer: Infinity });

if (error !== undefined) {
  throw error;
}

mkdirSync(buildFolder, { recursive: true });
writeFileSync(logFile, stdout);

if (status !== 0) {
  const problems = `${stdout}\n${stderr}`.split('\n').filter((line) => /\berror: |^e: |^\* What went wrong/.test(line));
  process.stderr.write(`The iOS app does not build. The full log is in ${logFile}.\n${[...new Set(problems)].join('\n')}\n`);
  process.exitCode = 1;
} else if (succeeds(await installSwiftLint(), ['analyze', '--strict', '--quiet', '--compiler-log-path', logFile, 'iosApp/iosApp'])) {
  process.stdout.write('The iOS app builds, and its Swift code has no unused code.\n');
} else {
  process.exitCode = 1;
}
