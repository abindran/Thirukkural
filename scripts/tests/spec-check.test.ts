import assert from 'node:assert/strict';
import { readFileSync } from 'node:fs';
import { test } from 'node:test';
import { stringify } from 'yaml';
import { checkSpecs } from '../spec-check.ts';

const spec = 'SDD/specs/demo.yml';
const logicTest = 'sharedLogic/src/commonTest/kotlin/DemoTest.kt';
const screenTest = 'sharedUI/src/jvmTest/kotlin/DemoTest.kt';
const webTest = 'webApp/tests/browser/demo.test.ts';
const story = { asA: 'reader', iWant: 'to read', soThat: 'I learn' };
const criterion = { id: 'DEMO-1', then: 'the app shall work' };
const kotlinText = '@Test\nfun demo1Works() {}';
const webText = "test('DEMO-1: works', () => {});";

const createSpec = (criteria: object[], changes: object = {}, storyChanges: object = {}): string => stringify({ feature: 'Demo', description: 'A demo.', useCases: [{ title: 'Read', story: { ...story, ...storyChanges }, criteria }], ...changes });

const check = (specText: string, tests: Record<string, string> = { [logicTest]: kotlinText }): string[] => checkSpecs(new Map([[spec, specText]]), new Map(Object.entries(tests)));

test('accepts every kind of criterion', () => {
  const criteria = [
    { ...criterion, when: 'a screen opens' },
    { id: 'DEMO-2', if: 'nothing is found', then: 'the app shall say so', planned: ['android', 'desktop', 'ios', 'web'] },
    { id: 'DEMO-3', then: 'the app shall vibrate', apps: ['android', 'ios'], manual: ['android'], planned: ['ios'] },
  ];

  assert.deepEqual(check(createSpec(criteria, { outOfScope: ['search'] })), []);
});

test('ignores tests without a criterion', () => {
  assert.deepEqual(check(createSpec([criterion]), { [logicTest]: `${kotlinText}\nfun readsHexColors() {}`, [webTest]: "test('works', () => {});" }), []);
});

test('accepts the template once its placeholders are replaced', () => {
  const template = readFileSync('SDD/skills/sdd-feature-spec/assets/spec-template.yml', 'utf8');
  const problem = 'SDD/specs/feature.yml: useCases.0.story.asA is not valid. Expected: Text without a period at the end, and without < or >';

  assert.deepEqual(checkSpecs(new Map([['SDD/specs/feature.yml', template.replaceAll(/<[^>]*>/g, 'text')]]), new Map()), []);
  assert.ok(checkSpecs(new Map([['SDD/specs/feature.yml', template]]), new Map()).includes(problem));
});

for (const { name, text, problem } of [
  { name: 'a missing field', text: createSpec([criterion], { description: undefined }), problem: "the file must have required property 'description'" },
  { name: 'an unknown field', text: createSpec([{ ...criterion, status: 'planned' }]), problem: 'useCases.0.criteria.0 has the unknown field "status"' },
  { name: 'a story without an outcome', text: createSpec([criterion], {}, { soThat: undefined }), problem: "useCases.0.story must have required property 'soThat'" },
  { name: 'the role "user"', text: createSpec([criterion], {}, { asA: 'user' }), problem: 'useCases.0.story.asA is not valid. Expected: A real person, such as a reader, a student, or the owner, not "user" or "system"' },
  { name: 'a use case without criteria', text: createSpec([]), problem: 'useCases.0.criteria must NOT have fewer than 1 items' },
  { name: 'both "when" and "if"', text: createSpec([{ ...criterion, when: 'one', if: 'two' }]), problem: 'useCases.0.criteria.0 is not valid. Expected: One behavior, with either "when" for a trigger or "if" for a mistake or failure, or neither when it always applies' },
  { name: 'a result without "shall"', text: createSpec([{ ...criterion, then: 'the app works' }]), problem: 'useCases.0.criteria.0.then is not valid. Expected: What must happen, in the form "the app shall ...", without a period at the end, and without < or >' },
  { name: 'a malformed id', text: createSpec([{ ...criterion, id: 'demo1' }]), problem: 'useCases.0.criteria.0.id is not valid. Expected: The file name in capitals and a number, such as KURAL-1' },
  { name: 'an unknown app', text: createSpec([{ ...criterion, apps: ['watch'] }]), problem: 'useCases.0.criteria.0.apps.0 must be equal to one of the allowed values' },
  { name: 'an empty file', text: '', problem: 'the file must be object' },
]) {
  test(`rejects ${name}`, () => {
    assert.deepEqual(check(text), [`${spec}: ${problem}`]);
  });
}

test('rejects invalid YAML', () => {
  const [problem = '', ...others] = check('feature: [');

  assert.ok(problem.startsWith(`${spec}: `));
  assert.deepEqual(others, []);
});

test('rejects other file types and names', () => {
  for (const file of ['SDD/specs/demo.md', 'SDD/specs/daily-demo.yml']) {
    assert.deepEqual(checkSpecs(new Map([[file, createSpec([criterion])]]), new Map()), [`${file}: a spec must be a .yml file named with one word in lowercase letters`]);
  }
});

for (const { name, changes, tests, problem } of [
  { name: 'a criterion without a test', changes: {}, tests: {}, problem: `${spec}: DEMO-1 has no test for android, desktop, ios, web` },
  { name: 'the apps that have no test', changes: {}, tests: { [screenTest]: kotlinText }, problem: `${spec}: DEMO-1 has no test for ios, web` },
  { name: 'only the apps that it is for', changes: { apps: ['android', 'ios'] }, tests: { [screenTest]: kotlinText }, problem: `${spec}: DEMO-1 has no test for ios` },
  { name: 'a planned app that has a test', changes: { planned: ['ios', 'web'] }, tests: { [logicTest]: kotlinText, [webTest]: webText }, problem: `${spec}: DEMO-1 has a test, so remove from "planned": web` },
  { name: 'an app that is planned and manual', changes: { planned: ['ios'], manual: ['ios'] }, tests: { [logicTest]: kotlinText }, problem: `${spec}: DEMO-1 is both planned and manual in ios` },
  { name: 'a planned app that it is not for', changes: { apps: ['web'], planned: ['ios'] }, tests: { [webTest]: webText }, problem: `${spec}: DEMO-1 is planned or manual in an app that it is not for: ios` },
  { name: 'an id that does not match its file', changes: { id: 'OTHER-1' }, tests: { [logicTest]: 'fun other1Works() {}' }, problem: `${spec}: OTHER-1 must start with "DEMO-"` },
  { name: 'a skipped web test', changes: {}, tests: { [logicTest]: kotlinText, [webTest]: webText.replace('test(', 'test.skip(') }, problem: `${webTest}: a test is skipped` },
  { name: 'a skipped Kotlin test', changes: {}, tests: { [logicTest]: `@Ignore\n${kotlinText}` }, problem: `${logicTest}: a test is skipped` },
]) {
  test(`reports ${name}`, () => {
    assert.deepEqual(check(createSpec([{ ...criterion, ...changes }]), tests), [problem]);
  });
}

test('accepts a planned app when only the shared logic has a test', () => {
  assert.deepEqual(check(createSpec([{ ...criterion, planned: ['ios'] }])), []);
});

test('counts a test of one platform only for its app', () => {
  const folders = { androidHostTest: 'android', jvmTest: 'desktop', iosTest: 'ios', jsTest: 'web' };

  for (const [folder, app] of Object.entries(folders)) {
    assert.deepEqual(check(createSpec([{ ...criterion, apps: [app] }]), { [`sharedLogic/src/${folder}/DemoTest.kt`]: kotlinText }), []);
    assert.equal(check(createSpec([criterion]), { [`sharedLogic/src/${folder}/DemoTest.kt`]: kotlinText }).length, 1);
  }
});

test('reports a repeated id', () => {
  assert.deepEqual(check(createSpec([criterion, criterion])), [`${spec}: DEMO-1 is used twice`]);
});

test('reports tests of an unknown criterion', () => {
  const planned = { ...criterion, planned: ['android', 'desktop', 'ios', 'web'] };

  assert.deepEqual(check(createSpec([planned]), { [logicTest]: 'fun demo10Works() {}', [webTest]: "test('DEMO-9: works', () => {});" }), [`${logicTest}: DEMO-10 is not in SDD/specs/`, `${webTest}: DEMO-9 is not in SDD/specs/`]);
});
