import assert from 'node:assert/strict';
import { existsSync, mkdirSync, mkdtempSync, readFileSync, readlinkSync, rmSync, symlinkSync, writeFileSync } from 'node:fs';
import { tmpdir } from 'node:os';
import { join } from 'node:path';
import { afterEach, test } from 'node:test';
import { checkSkillLinks, createSkillLinks } from './skill-links.ts';

const roots: string[] = [];

afterEach(() => {
  for (const root of roots.splice(0)) {
    rmSync(root, { recursive: true, force: true });
  }
});

const createProject = (skills: string[]): string => {
  const root = mkdtempSync(join(tmpdir(), 'skill-links-'));

  roots.push(root);

  for (const name of skills) {
    mkdirSync(join(root, 'SDD/skills', name), { recursive: true });
    writeFileSync(join(root, 'SDD/skills', name, 'SKILL.md'), name);
  }

  mkdirSync(join(root, '.claude/skills'), { recursive: true });

  return root;
};

test('links every skill', () => {
  const root = createProject(['first', 'second']);

  assert.equal(checkSkillLinks(root).length, 2);
  assert.deepEqual(createSkillLinks(root), ['Linked first', 'Linked second']);
  assert.equal(readFileSync(join(root, '.claude/skills/first/SKILL.md'), 'utf8'), 'first');
  assert.deepEqual(checkSkillLinks(root), []);
});

test('links third-party skills', () => {
  const root = createProject(['first', 'thirdparty/second']);

  assert.deepEqual(createSkillLinks(root), ['Linked first', 'Linked second']);
  assert.equal(readlinkSync(join(root, '.claude/skills/second')), '../../SDD/skills/thirdparty/second');
  assert.deepEqual(checkSkillLinks(root), []);
});

test('corrects the link of a skill that moved', () => {
  const root = createProject(['thirdparty/first']);

  symlinkSync('../../SDD/skills/first', join(root, '.claude/skills/first'));

  assert.equal(checkSkillLinks(root).length, 1);
  assert.deepEqual(createSkillLinks(root), ['Linked first']);
  assert.deepEqual(checkSkillLinks(root), []);
});

test('reports two skills with the same name', () => {
  const root = createProject(['first', 'thirdparty/first']);

  assert.deepEqual(createSkillLinks(root), ['Linked first']);
  assert.deepEqual(checkSkillLinks(root), ['SDD/skills/thirdparty/first has the same name as another skill, so rename one of them']);
});

test('changes nothing when every skill is linked', () => {
  const root = createProject(['first', 'second']);

  createSkillLinks(root);

  assert.deepEqual(createSkillLinks(root), []);
});

test('creates the link folder', () => {
  const root = createProject(['first']);

  rmSync(join(root, '.claude'), { recursive: true });

  assert.equal(checkSkillLinks(root).length, 1);
  assert.equal(existsSync(join(root, '.claude')), false);
  assert.deepEqual(createSkillLinks(root), ['Linked first']);
});

test('corrects a link to the wrong skill', () => {
  const root = createProject(['first', 'second']);

  symlinkSync('../../SDD/skills/second', join(root, '.claude/skills/first'));
  createSkillLinks(root);

  assert.equal(readlinkSync(join(root, '.claude/skills/first')), '../../SDD/skills/first');
});

test('removes the link of a deleted skill', () => {
  const root = createProject(['first']);

  createSkillLinks(root);
  symlinkSync('../../SDD/skills/deleted', join(root, '.claude/skills/deleted'));

  assert.deepEqual(checkSkillLinks(root), ['.claude/skills/deleted links to a skill that does not exist, so run "node SDD/scripts/link-skills.ts"']);
  assert.deepEqual(createSkillLinks(root), ['Removed deleted']);
});

test('leaves files that are not skill links alone', () => {
  const root = createProject(['second']);

  mkdirSync(join(root, '.claude/skills/personal'));
  symlinkSync('../../elsewhere', join(root, '.claude/skills/other'));

  assert.deepEqual(createSkillLinks(root), ['Linked second']);
  assert.equal(existsSync(join(root, '.claude/skills/personal')), true);
  assert.equal(readlinkSync(join(root, '.claude/skills/other')), '../../elsewhere');
});

test('reports a folder that blocks a skill link', () => {
  const root = createProject(['first']);

  mkdirSync(join(root, '.claude/skills/first'));
  writeFileSync(join(root, '.claude/skills/first/SKILL.md'), 'copy');

  assert.deepEqual(createSkillLinks(root), []);
  assert.equal(readFileSync(join(root, '.claude/skills/first/SKILL.md'), 'utf8'), 'copy');
  assert.deepEqual(checkSkillLinks(root), ['.claude/skills/first is not a link to SDD/skills/, so move or delete it yourself']);
});
