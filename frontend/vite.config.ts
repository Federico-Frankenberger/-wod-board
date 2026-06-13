import { defineConfig, mergeConfig } from 'vitest/config'
import viteReact from '@vitejs/plugin-react'

export default mergeConfig(
  { plugins: [viteReact()] },
  defineConfig({
    test: {
      environment: 'jsdom',
      globals: true,
      setupFiles: ['./src/test-setup.ts'],
    },
  })
)
