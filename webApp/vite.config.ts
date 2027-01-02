import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

/** Vite configuration of the web app. */
export default defineConfig({
  root: '.',
  plugins: [react()],
  build: {
    outDir: 'dist',
    emptyOutDir: true,
    target: ['chrome87', 'edge88', 'firefox78', 'safari14'],
  },
  server: { port: 8080 },
});
