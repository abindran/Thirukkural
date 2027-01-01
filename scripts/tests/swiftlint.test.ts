import assert from 'node:assert/strict';
import { test } from 'node:test';
import { succeeds, verifyChecksum } from '../swiftlint.ts';

const content = new TextEncoder().encode('abc');
const checksum = 'ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad';

test('accepts a download with the expected checksum', () => {
  assert.doesNotThrow(() => {
    verifyChecksum(content, checksum);
  });
});

test('rejects a download that was changed', () => {
  assert.throws(() => {
    verifyChecksum(new TextEncoder().encode('abd'), checksum);
  }, /The checksum of the download is/);
});

test('reports whether a command succeeded', () => {
  assert.equal(succeeds(process.execPath, ['-e', '']), true);
  assert.equal(succeeds(process.execPath, ['-e', 'process.exit(1)']), false);
});

test('throws when a command does not exist', () => {
  assert.throws(() => succeeds('a-command-that-does-not-exist', []), /ENOENT/);
});
