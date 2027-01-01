import assert from 'node:assert/strict';
import { readFileSync } from 'node:fs';
import { test } from 'node:test';
import { hasConfirmedTests } from '../pr-check.ts';

for (const file of ['.github/pull_request_template.md', '.github/PULL_REQUEST_TEMPLATE/bugfix.md']) {
  const template = readFileSync(file, 'utf8');

  test(`rejects ${file} while the box is empty`, () => {
    assert.equal(hasConfirmedTests(template), false);
  });

  for (const box of ['[x]', '[X]']) {
    test(`accepts ${file} once the box is ${box}`, () => {
      assert.equal(hasConfirmedTests(template.replace('[ ]', box)), true);
    });
  }

  test(`accepts ${file} with the line endings that GitHub sends`, () => {
    assert.equal(hasConfirmedTests(template.replace('[ ]', '[x]').replaceAll('\n', '\r\n')), true);
  });
}

for (const description of ['', 'I ran `pnpm test` on my machine', '- [x] Another box\n- [ ] I ran `pnpm test` on my machine']) {
  test(`rejects ${JSON.stringify(description)}`, () => {
    assert.equal(hasConfirmedTests(description), false);
  });
}
