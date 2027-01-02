const configPattern = /^\s*(SWIFT_\w+)\s*=/gm;
const projectPattern = /^\s*"?(SWIFT_\w+)(?:\[[^\]]*\])?"?\s*=/gm;

const settingNames = (text: string, pattern: RegExp): string[] => Array.from(text.matchAll(pattern), ([, name]) => name ?? '');

/** Returns the Swift settings of an `.xcconfig` file that an Xcode project sets too, which overrides that file. */
export const findOverriddenSettings = (config: string, project: string): string[] => {
  const projectSettings = new Set(settingNames(project, projectPattern));

  return settingNames(config, configPattern).filter((name) => projectSettings.has(name));
};
