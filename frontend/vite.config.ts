import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

export default defineConfig({
  plugins: [react()],
  server: {
    port: 52619,
    proxy: {
      '/api': {
        target: 'http://127.0.0.1:41837',
        changeOrigin: true,
      },
    },
  },
  preview: {
    port: 52620,
  },
});
