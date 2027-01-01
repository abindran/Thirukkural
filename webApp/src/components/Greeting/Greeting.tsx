import { useState } from 'react';
import type { AnimationEvent, ReactElement } from 'react';
import { getDictionary, Greeting as KotlinGreeting } from 'sharedLogic';
import { JSLogo } from '../JSLogo/JSLogo.tsx';
import './Greeting.scss';

/** A button that shows and hides the greeting from the shared Kotlin code. */
export const Greeting = (): ReactElement => {
  const dictionary = getDictionary();
  const greeting = new KotlinGreeting();
  const [isVisible, setIsVisible] = useState(false);
  const [isAnimating, setIsAnimating] = useState(false);

  const handleClick = (): void => {
    if (isVisible) {
      setIsAnimating(true);
    } else {
      setIsVisible(true);
    }
  };

  const handleAnimationEnd = (event: AnimationEvent<HTMLDivElement>): void => {
    if (event.animationName === 'fade-out') {
      setIsVisible(false);
      setIsAnimating(false);
    }
  };

  return (
    <div className="greeting-container">
      <button type="button" onClick={handleClick} className="greeting-button">
        {dictionary.greetingButton}
      </button>

      {isVisible && (
        <div className={isAnimating ? 'greeting-content fade-out' : 'greeting-content'} onAnimationEnd={handleAnimationEnd}>
          <JSLogo />
          <div>{dictionary.greetingFromReact(greeting.greet())}</div>
        </div>
      )}
    </div>
  );
};
