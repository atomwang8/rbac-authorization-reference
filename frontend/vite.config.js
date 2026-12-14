import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

// Dev: Vite on :5173 proxies /api to the Spring Boot backend on :8080.
// Build: output goes into the backend's static resources so a single
// jar serves UI + API same-origin — which is what the SAML profile
// needs for its redirect flow and session cookie.
export default defineConfig({
  plugins: [vue()],
  server: {
    proxy: {
      '/api': 'http://localhost:8080',
    },
  },
  build: {
    outDir: '../backend/src/main/resources/static',
    emptyOutDir: true,
  },
})
