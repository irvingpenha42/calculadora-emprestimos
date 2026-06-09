import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

// Encaminha as chamadas /api para o back-end Spring Boot durante o desenvolvimento.
export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
      },
    },
  },
});
