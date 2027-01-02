import assert from 'node:assert/strict';
import { readFileSync } from 'node:fs';
import { test } from 'node:test';

const cursorFolder = ['$', '{workspaceFolder}'].join('');

const isRecord = (value: unknown): value is Record<string, unknown> => typeof value === 'object' && value !== null && !Array.isArray(value);

const withoutEditorDifferences = (server: unknown): unknown => {
  assert.ok(isRecord(server));

  const { command, args } = server;
  const shared = Object.entries(server).filter(([key]) => key !== 'type');

  return {
    ...Object.fromEntries(shared),
    command: typeof command === 'string' ? command.replace(`${cursorFolder}/`, './') : command,
    args: Array.isArray(args) ? args.filter((arg) => arg !== '--project-dir' && arg !== cursorFolder) : args,
  };
};

const readServers = (file: string): Record<string, unknown> => {
  const config: unknown = JSON.parse(readFileSync(file, 'utf8'));

  assert.ok(isRecord(config) && isRecord(config['mcpServers']), `${file} has no mcpServers`);

  return Object.fromEntries(Object.entries(config['mcpServers']).map(([name, server]) => [name, withoutEditorDifferences(server)]));
};

test('Claude Code and Cursor use the same MCP servers', () => {
  const claudeServers = readServers('.mcp.json');

  assert.notDeepEqual(claudeServers, {});
  assert.deepEqual(readServers('.cursor/mcp.json'), claudeServers);
});
