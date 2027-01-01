import { existsSync, globSync, lstatSync, mkdirSync, readdirSync, readlinkSync, symlinkSync, unlinkSync } from 'node:fs';
import { basename, dirname, join } from 'node:path';

interface Skill {
  name: string;
  folder: string;
}

type LinkState = 'blocked' | 'correct' | 'missing' | 'wrong';

const skillFolder = 'SDD/skills';
const linkFolder = '.claude/skills';
const targetPrefix = '../../';
const targetFolder = `${targetPrefix}${skillFolder}/`;

const readSkills = (root: string): Skill[] =>
  globSync([`${skillFolder}/*/SKILL.md`, `${skillFolder}/thirdparty/*/SKILL.md`], { cwd: root })
    .map((file) => dirname(file).replaceAll('\\', '/'))
    .map((folder) => ({ name: basename(folder), folder }))
    .sort((a, b) => a.folder.localeCompare(b.folder));

const readDuplicates = (skills: Skill[]): Skill[] => skills.filter(({ name }, index) => skills.findIndex((skill) => skill.name === name) !== index);

const readLinkState = (root: string, { name, folder }: Skill): LinkState => {
  const path = join(root, linkFolder, name);
  const stats = lstatSync(path, { throwIfNoEntry: false });

  if (stats === undefined) {
    return 'missing';
  }

  if (!stats.isSymbolicLink() || !readlinkSync(path).startsWith(targetFolder)) {
    return 'blocked';
  }

  return readlinkSync(path) === `${targetPrefix}${folder}` ? 'correct' : 'wrong';
};

const readStaleLinks = (root: string, skills: Skill[]): string[] => {
  if (!existsSync(join(root, linkFolder))) {
    return [];
  }

  return readdirSync(join(root, linkFolder), { withFileTypes: true })
    .filter((entry) => entry.isSymbolicLink() && !skills.some(({ name }) => name === entry.name) && readlinkSync(join(root, linkFolder, entry.name)).startsWith(targetFolder))
    .map((entry) => entry.name);
};

const describeBlocked = (name: string): string => `${linkFolder}/${name} is not a link to ${skillFolder}/, so move or delete it yourself`;

/** Reports the skills in `SDD/skills/` and `SDD/skills/thirdparty/` that share a name or that `.claude/skills/` does not link to correctly, and links to skills that no longer exist. */
export const checkSkillLinks = (root: string): string[] => {
  const skills = readSkills(root);
  const duplicates = readDuplicates(skills);
  const problems = skills.flatMap((skill) => {
    const { name, folder } = skill;

    if (duplicates.includes(skill)) {
      return [`${folder} has the same name as another skill, so rename one of them`];
    }

    const state = readLinkState(root, skill);

    if (state === 'correct') {
      return [];
    }

    return [state === 'blocked' ? describeBlocked(name) : `${linkFolder}/${name} is ${state}, so run "node SDD/scripts/link-skills.ts"`];
  });

  return [...problems, ...readStaleLinks(root, skills).map((name) => `${linkFolder}/${name} links to a skill that does not exist, so run "node SDD/scripts/link-skills.ts"`)];
};

/** Links every skill in `SDD/skills/` and `SDD/skills/thirdparty/` from `.claude/skills/` and removes links to skills that no longer exist. It never touches anything else there. Returns what it changed. */
export const createSkillLinks = (root: string): string[] => {
  const skills = readSkills(root);
  const stale = readStaleLinks(root, skills);
  const duplicates = readDuplicates(skills);
  const states = skills.filter((skill) => !duplicates.includes(skill)).map((skill) => ({ ...skill, state: readLinkState(root, skill) }));
  const outdated = states.filter(({ state }) => state === 'missing' || state === 'wrong');

  mkdirSync(join(root, linkFolder), { recursive: true });

  for (const name of [...stale, ...outdated.filter(({ state }) => state === 'wrong').map((link) => link.name)]) {
    unlinkSync(join(root, linkFolder, name));
  }

  for (const { name, folder } of outdated) {
    symlinkSync(`${targetPrefix}${folder}`, join(root, linkFolder, name));
  }

  return [...outdated.map(({ name }) => `Linked ${name}`), ...stale.map((name) => `Removed ${name}`)];
};
