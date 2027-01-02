import type { ReactElement } from 'react';
import type { Kural } from 'sharedLogic';
import './Couplet.scss';

const fitToWidth = (lines: HTMLElement | null): (() => void) | undefined => {
  const section = lines?.parentElement ?? null;

  if (lines === null || section === null) {
    return undefined;
  }

  const observer = new ResizeObserver(() => {
    lines.style.setProperty('--couplet-scale', '1');
    lines.style.setProperty('--couplet-scale', Math.min(1, section.clientWidth / lines.offsetWidth).toString());
  });

  observer.observe(lines);
  observer.observe(section);

  return () => {
    observer.disconnect();
  };
};

/** A couplet below the name of its chapter. It always has two lines, so its text shrinks when the window is too narrow for them. */
export const Couplet = ({ kural }: { readonly kural: Kural }): ReactElement => (
  <section lang="ta" className="couplet">
    <h1 className="couplet-chapter">{kural.chapter}</h1>
    <p className="couplet-lines" ref={fitToWidth}>
      <span className="couplet-line">{kural.firstLine}</span>
      <span className="couplet-line">{kural.secondLine}</span>
    </p>
  </section>
);
