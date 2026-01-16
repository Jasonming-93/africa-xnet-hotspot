import { fileURLToPath, URL } from 'node:url'

import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import vueDevTools from 'vite-plugin-vue-devtools'

// https://vite.dev/config/
export default defineConfig({
  // "envDir":"./",
  plugins: [
    vue(),
    vueDevTools(),
  ],
  resolve: {
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url))
    },
  },

  define: {
    'import.meta.env.VITE_APP_API_URL': JSON.stringify('https://api.hotspot.etnet.co.ke'),
    'import.meta.env.VITE_APP_REQUEST_CHANNEL': JSON.stringify('web') // or whatever default value you want
  }
})


// export default defineConfig(({ command, mode }) => {
//   const env = loadEnv(mode, process.cwd(), '')
//   console.log("env", env)
//   return {
// 	define: {
//       'process.env': {
//         VITE_APP_BASE_URL: env.VITE_APP_BASE_URL,
//         VITE_APP_REQUEST_CHANNEL: env.VITE_APP_REQUEST_CHANNEL
//       }
//     }
//   }
// }
// )
