import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';
import { sharedTokenImporter } from './src/styles/sharedTokens.ts';

/** Vite configuration of the web app. */
export default defineConfig({
  root: '.',
  plugins: [react()],
  build: {
    outDir: 'dist',
    emptyOutDir: true,
    target: ['chrome87', 'edge88', 'firefox78', 'safari14', 'ios14'],
  },
  css: { preprocessorOptions: { scss: { importers: [sharedTokenImporter] } } },
  server: { port: 8080 },
});
