import { StrictMode } from 'react';
import { createRoot } from 'react-dom/client';
import { Greeting } from './components/Greeting/Greeting.tsx';
import { applyColors } from './styles/applyColors.ts';

const rootElement = document.getElementById('root');

if (rootElement === null) {
  throw new Error('Failed to find the root element');
}

applyColors(document.documentElement.style, window.matchMedia('(prefers-color-scheme: dark)'));

createRoot(rootElement).render(
  <StrictMode>
    <Greeting />
  </StrictMode>,
);
