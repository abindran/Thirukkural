interface Position {
  column: number;
  line: number;
}

/** Where a comment starts and ends. Lines count from 1 and columns from 0. */
export interface CommentRange {
  end: Position;
  start: Position;
}

/** The text of a comment that excludes a line from the checks for hardcoded text. */
export const exclusionText = 'No I18N';

/** Whether the text has a letter of any script. */
export const hasLetter = (text: string): boolean => /\p{L}/u.test(text);

/** Whether the text is a hex color with six digits, such as `#874d00`. */
export const isHexColor = (text: string): boolean => /^#[\da-f]{6}$/i.test(text);

/** Whether the text reads like a word or sentence for people, not like an identifier. */
export const looksLikeProse = (text: string): boolean => /^\s*\p{Lu}\p{Ll}/u.test(text) || /\p{L}\s+\p{L}/u.test(text);

/** The line that an exclusion comment covers: the next one if the comment stands alone, or else its own. */
export const findExcludedLine = ({ start, end }: CommentRange, lines: readonly string[]): number => {
  const before = (lines[start.line - 1] ?? '').slice(0, start.column);
  const after = (lines[end.line - 1] ?? '').slice(end.column);
  const standsAlone = /^\s*\{?\s*$/.test(before) && /^\s*\}?\s*$/.test(after);

  return standsAlone ? end.line + 1 : end.line;
};
