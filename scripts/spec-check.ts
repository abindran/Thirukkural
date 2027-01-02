import { basename } from 'node:path';
import { Ajv2020, type ErrorObject } from 'ajv/dist/2020.js';
import { parse } from 'yaml';
import schema from '../SDD/skills/sdd-feature-spec/assets/spec.schema.json' with { type: 'json' };

type App = 'android' | 'desktop' | 'ios' | 'web';

interface Criterion {
  id: string;
  apps?: App[];
  planned?: App[];
  manual?: App[];
}

interface Spec {
  useCases: { criteria: Criterion[] }[];
}

interface LocatedCriterion extends Criterion {
  file: string;
}

interface SpecResult {
  criteria: LocatedCriterion[];
  problems: string[];
}

interface Mention {
  file: string;
  id: string;
}

const allApps: App[] = ['android', 'desktop', 'ios', 'web'];
const sharedTests = 'sharedLogic/src/commonTest/';
const testFolders: { folder: string; apps: App[] }[] = [
  { folder: sharedTests, apps: allApps },
  { folder: 'sharedLogic/src/androidHostTest/', apps: ['android'] },
  { folder: 'sharedLogic/src/jvmTest/', apps: ['desktop'] },
  { folder: 'sharedLogic/src/iosTest/', apps: ['ios'] },
  { folder: 'sharedLogic/src/jsTest/', apps: ['web'] },
  { folder: 'sharedUI/src/', apps: ['android', 'desktop'] },
  { folder: 'webApp/tests/', apps: ['web'] },
];
const webTestPattern = /['"`]([A-Z]+-\d+): /g;
const kotlinTestPattern = /\bfun ([a-z]+)(\d+)[A-Z]/g;
const skippedTestPattern = /\b(?:describe|test)(?:\.\w+)*\.(?:fixme|skip|todo)\b|@Ignore\b/;
const isSpec = new Ajv2020({ allErrors: true, verbose: true }).compile<Spec>(schema);

const describeError = ({ instancePath, keyword, message, params, parentSchema }: ErrorObject): string => {
  const place = instancePath === '' ? 'the file' : instancePath.slice(1).replaceAll('/', '.');
  const hint: unknown = parentSchema?.['description'];

  if (keyword === 'additionalProperties') {
    return `${place} has the unknown field "${String(params['additionalProperty'])}"`;
  }

  return (keyword === 'pattern' || keyword === 'not') && typeof hint === 'string' ? `${place} is not valid. Expected: ${hint}` : `${place} ${message ?? 'is not valid'}`;
};

const parseSpec = (text: string): unknown => {
  try {
    return parse(text);
  } catch (error) {
    return error instanceof Error ? error : new Error(String(error));
  }
};

const readSpec = (file: string, text: string): SpecResult => {
  if (!/^[a-z]+\.yml$/.test(basename(file))) {
    return { criteria: [], problems: [`${file}: a spec must be a .yml file named with one word in lowercase letters`] };
  }

  const spec = parseSpec(text);

  if (spec instanceof Error) {
    return { criteria: [], problems: [`${file}: ${spec.message.split('\n')[0] ?? ''}`] };
  }

  if (!isSpec(spec)) {
    return { criteria: [], problems: (isSpec.errors ?? []).map((error) => `${file}: ${describeError(error)}`) };
  }

  return { criteria: spec.useCases.flatMap(({ criteria }) => criteria.map((criterion) => ({ ...criterion, file }))), problems: [] };
};

const readMentions = (file: string, text: string): Mention[] => {
  const ids = file.endsWith('.kt') ? [...text.matchAll(kotlinTestPattern)].map(([, name = '', number = '']) => `${name.toUpperCase()}-${number}`) : [...text.matchAll(webTestPattern)].map(([, id = '']) => id);

  return [...new Set(ids)].map((id) => ({ file, id }));
};

const findTestedApps = (files: string[]): Set<App> => new Set(testFolders.filter(({ folder }) => files.some((file) => file.startsWith(folder))).flatMap(({ apps }) => apps));

const checkApps = ({ id, apps = allApps, planned = [], manual = [] }: Criterion, testFiles: string[]): string[] => {
  const testedApps = findTestedApps(testFiles);
  const appsWithOwnTest = findTestedApps(testFiles.filter((file) => !file.startsWith(sharedTests)));
  const list = (problem: string, affected: App[]): string[] => (affected.length > 0 ? [`${id} ${problem} ${affected.join(', ')}`] : []);

  return [
    ...list(
      'is planned or manual in an app that it is not for:',
      [...new Set([...planned, ...manual])].filter((app) => !apps.includes(app)),
    ),
    ...list(
      'is both planned and manual in',
      planned.filter((app) => manual.includes(app)),
    ),
    ...list(
      'has a test, so remove from "planned":',
      planned.filter((app) => appsWithOwnTest.has(app)),
    ),
    ...list(
      'has no test for',
      apps.filter((app) => !testedApps.has(app) && !planned.includes(app) && !manual.includes(app)),
    ),
  ];
};

const checkCriterion = (criterion: LocatedCriterion, index: number, criteria: LocatedCriterion[], mentions: Mention[]): string[] => {
  const { file, id } = criterion;
  const prefix = basename(file, '.yml').toUpperCase();
  const testFiles = mentions.filter((mention) => mention.id === id).map((mention) => mention.file);

  return [...(id.startsWith(`${prefix}-`) ? [] : [`${id} must start with "${prefix}-"`]), ...(criteria.findIndex((other) => other.id === id) === index ? [] : [`${id} is used twice`]), ...checkApps(criterion, testFiles)].map((problem) => `${file}: ${problem}`);
};

/** Reports specs that do not match their schema, criteria that an app neither tests nor lists as planned or manual, and tests that are skipped or name an unknown criterion. Both parameters map a file path to its text. */
export const checkSpecs = (specs: Map<string, string>, tests: Map<string, string>): string[] => {
  const results = [...specs].map(([file, text]) => readSpec(file, text));
  const criteria = results.flatMap((result) => result.criteria);
  const problems = results.flatMap((result) => result.problems);

  if (problems.length > 0) {
    return problems;
  }

  const knownIds = new Set(criteria.map(({ id }) => id));
  const mentions = [...tests].flatMap(([file, text]) => readMentions(file, text));

  return [...criteria.flatMap((criterion, index) => checkCriterion(criterion, index, criteria, mentions)), ...mentions.filter(({ id }) => !knownIds.has(id)).map(({ file, id }) => `${file}: ${id} is not in SDD/specs/`), ...[...tests].filter(([, text]) => skippedTestPattern.test(text)).map(([file]) => `${file}: a test is skipped`)];
};
