import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

// 联调说明：后端跑在 8082，前端 dev 服务器跑在 5175。
// 通过 /api 代理把请求转发到后端，规避跨域。
export default defineConfig({
  plugins: [vue()],
  server: {
    host: '0.0.0.0', // 允许手机通过局域网 IP 访问
    port: 5175,
    allowedHosts: true, // 允许内网穿透域名（trycloudflare 等）访问
    proxy: {
      '/api': {
        target: 'http://localhost:8082',
        changeOrigin: true
      },
      '/uploads': {
        target: 'http://localhost:8082',
        changeOrigin: true
      }
    }
  }
})
