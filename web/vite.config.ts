import react from '@vitejs/plugin-react'
import { defineConfig, type ProxyOptions } from 'vite'

const makeProxy = (target: string): ProxyOptions => ({
  target,
  changeOrigin: true,
  configure: (proxy) => {
    proxy.on('proxyReq', (proxyReq) => {
      proxyReq.removeHeader('origin')
    })
  },
})

// https://vite.dev/config/
export default defineConfig({
  plugins: [react()],
  server: {
    proxy: {
      '^/api/v1/restaurants/[^/]+/orders': makeProxy('http://localhost:8083'),
      '/api/v1/orders': makeProxy('http://localhost:8083'),
      '/api/v1/payments': makeProxy('http://localhost:8083'),
      '/api/v1/notifications': makeProxy('http://localhost:8085'),
      '/api/v1/reviews': makeProxy('http://localhost:8085'),
    },
  },
})