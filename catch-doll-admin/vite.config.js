import { defineConfig, loadEnv } from 'vite'
import vue from '@vitejs/plugin-vue'
import { resolve } from 'path'

export default defineConfig(({ mode }) => {
  const env = loadEnv(mode, process.cwd(), '')

  return {
    plugins: [vue()],
    resolve: {
      alias: {
        '@': resolve(__dirname, 'src')
      }
    },
    server: {
      port: 3000,
      proxy: {
        '/api': {
          target: env.VITE_API_PROXY_TARGET || 'http://127.0.0.1:8080',
          changeOrigin: true
        }
      }
    },
    build: {
      rollupOptions: {
        output: {
          manualChunks(id) {
            const normalizedId = id.replace(/\\/g, '/')

            if (!normalizedId.includes('/node_modules/')) {
              return undefined
            }

            if (normalizedId.includes('/@element-plus/icons-vue/')) {
              return 'icons'
            }

            if (normalizedId.includes('/element-plus/')) {
              if (normalizedId.includes('/es/components/table/')) {
                return 'element-table'
              }

              if (normalizedId.includes('/es/components/date-picker/')) {
                return 'element-date-picker'
              }

              if (
                normalizedId.includes('/es/components/message/') ||
                normalizedId.includes('/es/components/message-box/')
              ) {
                return 'element-feedback'
              }

              return 'element-core'
            }

            if (
              normalizedId.includes('/vue/') ||
              normalizedId.includes('/vue-router/') ||
              normalizedId.includes('/pinia/')
            ) {
              return 'vue'
            }

            if (normalizedId.includes('/axios/')) {
              return 'axios'
            }

            return undefined
          }
        }
      }
    }
  }
})
