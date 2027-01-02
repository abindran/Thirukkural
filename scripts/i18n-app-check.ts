import { exclusionText, findExcludedLine, hasLetter, isHexColor, type CommentRange } from './i18n-text.ts';

/** A language that the apps are written in, other than TypeScript. */
export type AppLanguage = 'kotlin' | 'swift';

/** A problem on one line of a source file. Lines count from 1. */
export interface TextProblem {
  line: number;
  message: string;
}

interface Syntax {
  character: RegExp | undefined;
  close: string;
  open: string;
  variable: RegExp | undefined;
}

interface Finding {
  line: number;
  text: string;
}

const syntaxes: Record<AppLanguage, Syntax> = {
  kotlin: { character: /^'(?:\\[^']+|[^'\\\n])'/u, close: '}', open: '${', variable: /^\$[\p{L}_]\w*/u },
  swift: { character: undefined, close: ')', open: '\\(', variable: undefined },
};

class Scanner {
  readonly comments: CommentRange[] = [];
  readonly findings: Finding[] = [];
  readonly #code: string;
  readonly #language: AppLanguage;
  readonly #syntax: Syntax;
  #index = 0;

  constructor(code: string, language: AppLanguage) {
    this.#code = code;
    this.#language = language;
    this.#syntax = syntaxes[language];
  }

  scan(): void {
    while (this.#index < this.#code.length) {
      this.#step();
    }
  }

  #step(): void {
    if (this.#startsWith('//')) {
      this.#readComment(this.#findLineEnd());
    } else if (this.#startsWith('/*')) {
      this.#readComment(this.#findBlockEnd());
    } else if (this.#startsWith('"')) {
      this.#readString(this.#startsWith('"""') ? '"""' : '"');
    } else if (!this.#skip(this.#syntax.character)) {
      this.#index += 1;
    }
  }

  #startsWith(text: string): boolean {
    return this.#code.startsWith(text, this.#index);
  }

  #skip(pattern: RegExp | undefined): boolean {
    const length = pattern?.exec(this.#code.slice(this.#index))?.[0].length ?? 0;

    this.#index += length;

    return length > 0;
  }

  #positionOf(index: number): CommentRange['start'] {
    const lines = this.#code.slice(0, index).split('\n');

    return { column: lines.at(-1)?.length ?? 0, line: lines.length };
  }

  #findLineEnd(): number {
    const end = this.#code.indexOf('\n', this.#index);

    return end === -1 ? this.#code.length : end;
  }

  #findBlockEnd(): number {
    let depth = 0;

    for (const mark of this.#code.slice(this.#index).matchAll(/\/\*|\*\//g)) {
      depth += mark[0] === '/*' ? 1 : -1;

      if (depth === 0) {
        return this.#index + mark.index + mark[0].length;
      }
    }

    return this.#code.length;
  }

  #readComment(end: number): void {
    const text = this.#code.slice(this.#index, end).replaceAll(/^\/[/*]|\*\/$/g, '');

    if (text.trim() === exclusionText) {
      this.comments.push({ end: this.#positionOf(end), start: this.#positionOf(this.#index) });
    }

    this.#index = end;
  }

  #readString(quote: string): void {
    const start = this.#index;
    const hasEscapes = this.#language === 'swift' || quote === '"';
    let text = '';

    this.#index += quote.length;

    while (this.#index < this.#code.length && !this.#startsWith(quote)) {
      text += this.#readPiece(hasEscapes);
    }

    this.#index += quote.length;

    if (hasLetter(text) && !isHexColor(text)) {
      this.findings.push({
        line: this.#positionOf(start).line,
        text: this.#code
          .slice(start + quote.length, this.#index - quote.length)
          .trim()
          .replaceAll(/\s+/g, ' '),
      });
    }
  }

  #readPiece(hasEscapes: boolean): string {
    if (this.#startsWith(this.#syntax.open)) {
      this.#readInterpolation();

      return '';
    }

    if (this.#skip(this.#syntax.variable) || (hasEscapes && this.#skip(/^\\[^u]/))) {
      return '';
    }

    this.#index += 1;

    return this.#code.charAt(this.#index - 1);
  }

  #readInterpolation(): void {
    const { close, open } = this.#syntax;
    let depth = 1;

    this.#index += open.length;

    while (this.#index < this.#code.length && depth > 0) {
      if (this.#startsWith(open.slice(-1))) {
        depth += 1;
      } else if (this.#startsWith(close)) {
        depth -= 1;
      }

      this.#step();
    }
  }
}

/** Finds every string with a letter in Kotlin or Swift code, except hex colors, because it may be visible text. A `No I18N` comment on the same line, or alone on the line above, excludes a line, and is a problem itself if it excludes nothing. */
export const checkI18nApp = (code: string, language: AppLanguage): TextProblem[] => {
  const scanner = new Scanner(code, language);

  scanner.scan();

  const lines = code.split('\n');
  const exclusions = scanner.comments.map((comment) => ({ covers: findExcludedLine(comment, lines), line: comment.start.line }));
  const untranslated = scanner.findings.filter(({ line }) => !exclusions.some(({ covers }) => covers === line)).map(({ line, text }) => ({ line, message: `Move "${text}" to the dictionaries in sharedLogic, or mark it with a "${exclusionText}" comment if users never see it or it must not be translated.` }));
  const unused = exclusions.filter(({ covers }) => !scanner.findings.some(({ line }) => covers === line)).map(({ line }) => ({ line, message: `Remove this "${exclusionText}" comment. It excludes nothing.` }));

  return [...untranslated, ...unused].sort((first, second) => first.line - second.line);
};
