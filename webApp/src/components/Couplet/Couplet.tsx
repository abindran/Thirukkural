import type { ReactElement } from 'react';
import type { Kural } from 'sharedLogic';
import './Couplet.scss';

/** A couplet below the name of its chapter. */
export const Couplet = ({ kural }: { readonly kural: Kural }): ReactElement => (
  <section lang="ta" className="couplet">
    <h1 className="couplet-chapter">{kural.chapter}</h1>
    <p className="couplet-lines">
      <span className="couplet-line">{kural.firstLine}</span>
      <span className="couplet-line">{kural.secondLine}</span>
    </p>
  </section>
);
