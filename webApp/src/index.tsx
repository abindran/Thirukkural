import { StrictMode } from 'react';
import { createRoot } from 'react-dom/client';
import { getFirstKural } from 'sharedLogic';
import { Couplet } from './components/Couplet/Couplet.tsx';
import { Greeting } from './components/Greeting/Greeting.tsx';

const rootElement = document.getElementById('root');

if (rootElement === null) {
  throw new Error('Failed to find the root element');
}

createRoot(rootElement).render(
  <StrictMode>
    <Couplet kural={getFirstKural()} />
    <Greeting />
  </StrictMode>,
);
