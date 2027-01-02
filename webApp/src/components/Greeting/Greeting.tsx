import { useState } from 'react';
import type { ReactElement } from 'react';
import { getDictionary, Greeting as KotlinGreeting } from 'sharedLogic';
import { JSLogo } from '../JSLogo/JSLogo.tsx';
import './Greeting.scss';

/** A button that shows and hides the greeting from the shared Kotlin code. */
export const Greeting = (): ReactElement => {
  const dictionary = getDictionary();
  const greeting = new KotlinGreeting();
  const [isShown, setIsShown] = useState(false);

  return (
    <div className="greeting-container">
      <button
        type="button"
        onClick={() => {
          setIsShown(!isShown);
        }}
        className="greeting-button"
      >
        {dictionary.greetingButton}
      </button>

      <div className={isShown ? 'greeting-content shown' : 'greeting-content'}>
        <JSLogo />
        <div>{dictionary.greetingFromReact(greeting.greet())}</div>
      </div>
    </div>
  );
};
