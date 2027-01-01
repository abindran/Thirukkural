import { spawnSync } from 'node:child_process';
import { createHash } from 'node:crypto';
import { existsSync, mkdirSync, renameSync, rmSync, writeFileSync } from 'node:fs';
import { join } from 'node:path';

const version = '0.65.1';
const checksum = 'c1e429b0599cf1b516f369a2d9ec04eaf0e436f3c12b637df8851fa52ff694d0';
const url = `https://github.com/realm/SwiftLint/releases/download/${version}/portable_swiftlint.zip`;
const cacheFolder = 'node_modules/.cache/swiftlint';

/** Throws unless the SHA-256 checksum of a downloaded file is the expected one. */
export const verifyChecksum = (content: Uint8Array, expected: string): void => {
  const actual = createHash('sha256').update(content).digest('hex');

  if (actual !== expected) {
    throw new Error(`The checksum of the download is ${actual}, not ${expected}.`);
  }
};

/** Runs a command, showing its output, and returns whether it succeeded. */
export const succeeds = (command: string, args: readonly string[]): boolean => {
  const { error, status } = spawnSync(command, args, { stdio: 'inherit' });

  if (error !== undefined) {
    throw error;
  }

  return status === 0;
};

/** Returns the path of the pinned SwiftLint, after downloading it if it is missing. */
export const installSwiftLint = async (): Promise<string> => {
  const folder = join(cacheFolder, version);
  const executable = join(folder, 'swiftlint');

  if (existsSync(executable)) {
    return executable;
  }

  const response = await fetch(url);

  if (!response.ok) {
    throw new Error(`Downloading ${url} failed with status ${response.status.toString()}.`);
  }

  const content = new Uint8Array(await response.arrayBuffer());
  verifyChecksum(content, checksum);

  const temporaryFolder = `${folder}-${process.pid.toString()}`;
  const archive = join(temporaryFolder, 'swiftlint.zip');
  mkdirSync(temporaryFolder, { recursive: true });
  writeFileSync(archive, content);

  if (!succeeds('unzip', ['-q', archive, '-d', temporaryFolder])) {
    throw new Error(`Unpacking ${archive} failed.`);
  }

  rmSync(archive);
  rmSync(folder, { recursive: true, force: true });
  renameSync(temporaryFolder, folder);

  return executable;
};
