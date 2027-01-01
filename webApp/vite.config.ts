import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

/** Vite configuration of the web app. */
export default defineConfig({
  root: '.',
  plugins: [react()],
  build: {
    outDir: 'dist',
    emptyOutDir: true,
  },
  server: { port: 8080 },
});
